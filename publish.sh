#!/bin/bash
# Auto Clicker 发布脚本
#
# 用法：
#   1. 先在 GitHub 网页手动创建一个空仓库（建议名：autoclicker-neoforge）
#      注意：不要勾选 "Initialize this repository with a README"
#   2. 确保本机已配置 GitHub 凭据（git config credential.helper / gh auth login / PAT）
#   3. 运行： ./publish.sh https://github.com/<你的用户名>/autoclicker-neoforge.git
#
# 本脚本会：推送全部源码到 main 分支，并给出创建 Release 的指引。

set -e

REPO_URL="$1"
if [ -z "$REPO_URL" ]; then
  echo "用法: ./publish.sh <GitHub仓库URL>"
  echo "示例: ./publish.sh https://github.com/ChenjunMC/autoclicker-neoforge.git"
  exit 1
fi

cd "$(dirname "$0")"

echo "==> 配置远程仓库"
git remote remove origin 2>/dev/null || true
git remote add origin "$REPO_URL"
git branch -M main

echo "==> 推送源码"
git push -u origin main

echo ""
echo "==> 推送完成！"
echo "下一步：在 GitHub 仓库页面点击 Releases → Create a new release"
echo "  Tag:        v1.0.0"
echo "  Title:      Auto Clicker v1.0.0 (MC 1.21.11 NeoForge)"
echo "  Attachment: 上传 /workspace/AutoClicker-mod.zip（可选）"
echo "  Description: 可复制 README.md 中的功能列表"
