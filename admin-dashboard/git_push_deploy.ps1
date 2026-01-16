
# Navigate to the parent directory (isp root)
Set-Location ..

# Initialize Git if not already
if (-not (Test-Path ".git")) {
    git init
    Write-Host "Git initialized."
}

# Remove origin if it exists to ensure we use the new URL
git remote remove origin 2>$null

# Add the specific remote provided by user
git remote add origin https://github.com/Jasonming-93/africa-xnet-hotspot.git
Write-Host "Remote added."

# Add all files
git add .
Write-Host "Files added."

# Commit
git commit -m "Initial commit: Import ISP system projects"
Write-Host "Committed."

# Rename branch to main
git branch -M main

# Attempt push
Write-Host "Attempting push... (You may need to authenticate if a popup appears, or this may fail if no credentials are cached)"
git push -u origin main
