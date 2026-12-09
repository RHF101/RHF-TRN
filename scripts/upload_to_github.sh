#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
REMOTE="${1:-https://github.com/RHF101/RHF-TRN.git}"
git init
git add .
git commit -m "Initial RHF TRN Android project" || true
git branch -M main
git remote remove origin 2>/dev/null || true
git remote add origin "$REMOTE"
git push -u origin main
echo "Upload selesai. Credential tidak disimpan oleh script."
