
param(
    [ValidateSet(
        "Status",
        "Sync",
        "Test",
        "StartFeature",
        "Commit",
        "MergeDevelop",
        "Release"
    )]
    [string]$Action = "Status",

    [string]$FeatureName = "",

    [string]$BaseBranch = "",

    [string]$Message = "",

    [switch]$OverwriteConflicts
)

$ErrorActionPreference = "Stop"

# --------------------------------------------------
# CONFIGURATION
# --------------------------------------------------

$ProjectRoot = $PSScriptRoot
$ReferenceRoot = Join-Path (Split-Path $ProjectRoot -Parent) "todo_project"
$RemoteName = "origin"
$DevelopBranch = "develop"
$MainBranch = "main"

# --------------------------------------------------
# HELPER FUNCTIONS
# --------------------------------------------------

function Write-Info($Message) {
    Write-Host "[INFO] $Message" -ForegroundColor Cyan
}

function Write-Success($Message) {
    Write-Host "[SUCCESS] $Message" -ForegroundColor Green
}

function Write-WarningMessage($Message) {
    Write-Host "[WARNING] $Message" -ForegroundColor Yellow
}

function Write-ErrorMessage($Message) {
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

function Invoke-Git {
    param([string[]]$GitArgs)

    & git @GitArgs

    if ($LASTEXITCODE -ne 0) {
        throw "Git command failed: git $($GitArgs -join ' ')"
    }
}

function Assert-Project {
    if (!(Test-Path (Join-Path $ProjectRoot "pom.xml"))) {
        throw "pom.xml not found. Invalid project directory."
    }

    if (!(Test-Path (Join-Path $ProjectRoot ".git"))) {
        throw "Git repository not found."
    }

    if (!(Test-Path $ReferenceRoot)) {
        throw "Reference project not found: $ReferenceRoot"
    }

    if (!(Get-Command mvn -ErrorAction SilentlyContinue)) {
        throw "Maven is not installed or not available in PATH."
    }

    Set-Location $ProjectRoot
}

function Get-CurrentBranch {
    $branch = git branch --show-current

    if ($LASTEXITCODE -ne 0 -or !$branch) {
        throw "Cannot determine current Git branch."
    }

    return $branch.Trim()
}

function Get-WorkingTreeChanges {
    $result = git status --porcelain

    if ($LASTEXITCODE -ne 0) {
        throw "Cannot read Git status."
    }

    return @($result | Where-Object { $_.Trim() -ne "" })
}

function Assert-CleanWorkingTree {
    $changes = Get-WorkingTreeChanges

    if ($changes.Count -gt 0) {
        throw "Working tree is not clean. Commit or safely preserve your changes first."
    }
}

function Assert-NoStagedChanges {
    git diff --cached --quiet

    if ($LASTEXITCODE -ne 0) {
        throw "There are already staged changes. Review them before continuing."
    }
}

function Invoke-Tests {
    Write-Info "Running Maven tests..."

    & mvn test

    if ($LASTEXITCODE -ne 0) {
        throw "Maven tests failed. Commit and merge are blocked."
    }

    Write-Success "All Maven tests passed."
}

function Confirm-Action {
    param([string]$Prompt)

    $answer = Read-Host "$Prompt (yes/no)"

    if ($answer -ne "yes") {
        throw "Operation cancelled by user."
    }
}

# --------------------------------------------------
# STATUS
# --------------------------------------------------

function Show-ProjectStatus {
    Write-Host "`n========== PROJECT STATUS ==========" -ForegroundColor Magenta

    Write-Info "Current branch:"
    Invoke-Git @("branch", "--show-current")

    Write-Info "Working tree:"
    Invoke-Git @("status", "--short")

    Write-Info "Branches:"
    Invoke-Git @("branch", "-avv")

    Write-Info "Recent commits:"
    Invoke-Git @("log", "--oneline", "--graph", "--decorate", "-15")

    Write-Host "`n========== END STATUS ==========" -ForegroundColor Magenta
}

# --------------------------------------------------
# SYNC REFERENCE FILES
# --------------------------------------------------

function Sync-ReferenceFiles {
    Write-Info "Comparing reference project with current project..."

    $sourceRoot = Join-Path $ReferenceRoot "src"
    $destinationRoot = Join-Path $ProjectRoot "src"

    if (!(Test-Path $sourceRoot)) {
        throw "Reference src directory not found."
    }

    $copied = 0
    $conflicts = 0
    $same = 0

    $files = Get-ChildItem $sourceRoot -Recurse -File

    foreach ($file in $files) {
        $relative = $file.FullName.Substring(
            $sourceRoot.Length
        ).TrimStart('\')

        $destination = Join-Path $destinationRoot $relative

        $destinationDirectory = Split-Path $destination -Parent

        if (!(Test-Path $destination)) {
            New-Item -ItemType Directory `
                -Force `
                -Path $destinationDirectory | Out-Null

            Copy-Item $file.FullName $destination

            Write-Success "Added: $relative"
            $copied++
            continue
        }

        $sourceHash = (Get-FileHash $file.FullName -Algorithm SHA256).Hash
        $destinationHash = (Get-FileHash $destination -Algorithm SHA256).Hash

        if ($sourceHash -eq $destinationHash) {
            $same++
            continue
        }

        $conflicts++

        Write-WarningMessage "Different file detected: $relative"

        if ($OverwriteConflicts) {
            Copy-Item $file.FullName $destination -Force
            Write-Success "Overwritten: $relative"
        }
        else {
            Write-WarningMessage "Preserved current file: $relative"
        }
    }

    Write-Host ""
    Write-Info "New files copied: $copied"
    Write-Info "Identical files: $same"
    Write-Info "Different files: $conflicts"

    if ($conflicts -gt 0 -and !$OverwriteConflicts) {
        Write-WarningMessage "Conflicting files were not modified."
        Write-WarningMessage "Use -OverwriteConflicts only after reviewing differences."
    }
}

# --------------------------------------------------
# START FEATURE BRANCH
# --------------------------------------------------

function Start-FeatureBranch {
    if ([string]::IsNullOrWhiteSpace($FeatureName)) {
        throw "FeatureName is required."
    }

    if ($FeatureName -notmatch '^[a-z0-9][a-z0-9-]*$') {
        throw "FeatureName must contain lowercase letters, numbers and hyphens only."
    }

    $branchName = "feature/$FeatureName"

    Assert-NoStagedChanges

    git diff --quiet
    
    if ($LASTEXITCODE -ne 0) {
        throw "Tracked files have uncommitted modifications. Commit or preserve them first."
    }

    Invoke-Git @("fetch", $RemoteName, "--prune")

    $local = git branch --list $branchName
    $remote = git branch -r --list "$RemoteName/$branchName"

    if ($local) {
        throw "Local branch already exists: $branchName"
    }

    if ($remote) {
        throw "Remote branch already exists: $branchName"
    }

    if ([string]::IsNullOrWhiteSpace($BaseBranch)) {
        $BaseBranch = Get-CurrentBranch
    }

    $baseExists = git branch --list $BaseBranch

    if (!$baseExists) {
        throw "Base branch does not exist locally: $BaseBranch"
    }

    Write-Info "Creating $branchName from $BaseBranch"

    Invoke-Git @("switch", $BaseBranch)
    Invoke-Git @("pull", "--ff-only", $RemoteName, $BaseBranch)
    Invoke-Git @("switch", "-c", $branchName)

    Invoke-Git @("push", "-u", $RemoteName, $branchName)

    Write-Success "Feature branch created and pushed: $branchName"
}

# --------------------------------------------------
# COMMIT AND PUSH
# --------------------------------------------------

function Commit-Changes {
    if ([string]::IsNullOrWhiteSpace($Message)) {
        throw "Commit message is required."
    }

    if ($Message -notmatch '^(feat|fix|test|docs|refactor|chore|style|perf)(\([a-z0-9-]+\))?: .+') {
        throw "Use Conventional Commit format, e.g. feat(service): Add todo service."
    }

    $branch = Get-CurrentBranch

    if ($branch -eq $MainBranch -or $branch -eq $DevelopBranch) {
        throw "Direct commits to main/develop are blocked."
    }

    Assert-NoStagedChanges

    Invoke-Tests

    Write-Info "Staging project source files..."

    Invoke-Git @(
        "add",
        "-A",
        "--",
        "src",
        "pom.xml",
        "README.md",
        ".gitignore"
    )

    git diff --cached --quiet

    if ($LASTEXITCODE -eq 0) {
        Write-WarningMessage "No changes to commit."
        return
    }

    Write-Info "Reviewing staged changes:"
    Invoke-Git @("diff", "--cached", "--stat")

    Confirm-Action "Create commit on $branch?"

    Invoke-Git @("commit", "-m", $Message)

    Invoke-Git @("push", $RemoteName, $branch)

    Write-Success "Commit created and pushed successfully."
}

# --------------------------------------------------
# MERGE FEATURE INTO DEVELOP
# --------------------------------------------------

function Merge-IntoDevelop {
    $featureBranch = Get-CurrentBranch

    if ($featureBranch -notmatch '^feature/') {
        throw "You must be on a feature branch to merge into develop."
    }

    Assert-CleanWorkingTree

    Invoke-Tests

    Confirm-Action "Merge $featureBranch into develop?"

    Invoke-Git @("fetch", $RemoteName, "--prune")
    Invoke-Git @("switch", $DevelopBranch)
    Invoke-Git @("pull", "--ff-only", $RemoteName, $DevelopBranch)

    try {
        Invoke-Git @(
            "merge",
            "--no-ff",
            $featureBranch,
            "-m",
            "merge: Integrate $featureBranch into develop"
        )

        Invoke-Tests

        Invoke-Git @("push", $RemoteName, $DevelopBranch)

        Write-Success "$featureBranch merged into develop."
    }
    catch {
        Write-ErrorMessage $_
        Write-WarningMessage "Merge may need manual conflict resolution."
        Write-WarningMessage "Do not run another merge until Git status is checked."
        throw
    }
}

# --------------------------------------------------
# RELEASE DEVELOP INTO MAIN
# --------------------------------------------------

function Release-ToMain {
    Assert-CleanWorkingTree

    Confirm-Action "Release develop into main? Type yes to continue."

    Invoke-Git @("fetch", $RemoteName, "--prune")
    Invoke-Git @("switch", $DevelopBranch)
    Invoke-Git @("pull", "--ff-only", $RemoteName, $DevelopBranch)

    Invoke-Tests

    Invoke-Git @("switch", $MainBranch)
    Invoke-Git @("pull", "--ff-only", $RemoteName, $MainBranch)

    try {
        Invoke-Git @(
            "merge",
            "--no-ff",
            $DevelopBranch,
            "-m",
            "release: Merge develop into main"
        )

        Invoke-Tests

        Confirm-Action "Push release to origin/main?"

        Invoke-Git @("push", $RemoteName, $MainBranch)

        Write-Success "Release completed."
    }
    catch {
        Write-ErrorMessage $_
        Write-WarningMessage "Check Git status before continuing."
        throw
    }
}

# --------------------------------------------------
# MAIN
# --------------------------------------------------

try {
    Assert-Project

    Write-Host ""
    Write-Host "====================================" -ForegroundColor Magenta
    Write-Host "       TODO PROJECT MANAGER" -ForegroundColor Magenta
    Write-Host "====================================" -ForegroundColor Magenta

    switch ($Action) {
        "Status" {
            Show-ProjectStatus
        }

        "Sync" {
            Sync-ReferenceFiles
        }

        "Test" {
            Invoke-Tests
        }

        "StartFeature" {
            Start-FeatureBranch
        }

        "Commit" {
            Commit-Changes
        }

        "MergeDevelop" {
            Merge-IntoDevelop
        }

        "Release" {
            Release-ToMain
        }
    }

    Write-Success "Operation finished."
}
catch {
    Write-ErrorMessage $_
    exit 1
}
