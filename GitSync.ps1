$ErrorActionPreference = "Stop"

Write-Host "Initializing Git repository..."
if (-not (Test-Path ".git")) {
    git init
}

Write-Host "Configuring Git profile..."
git config user.name "Jayson Rivers"
git config user.email "jedidragonsurfer@example.com"

Write-Host "Staging files..."
git add .

Write-Host "Committing changes..."
git commit -m "Initial commit for DragonMDM Enterprise Zero-Trust DPC"

Write-Host "Pushing to GitHub via GitHub CLI..."
# Make sure gh is installed and authenticated
gh repo create DragonMDM --private --source=. --remote=origin --push

Write-Host "Git Sync Complete."
