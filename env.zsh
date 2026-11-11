# 在当前终端加载 363 毕设工具链，不修改全局终端配置。
_grad363_runtime_file="${GRAD363_ENV_FILE:-$HOME/.local/share/grad-363/env.zsh}"

if [[ ! -r "$_grad363_runtime_file" ]]; then
    print -u2 -- "363 环境文件不存在或不可读：$_grad363_runtime_file。请按 docs/environment.md 配置本机工具链。"
    unset _grad363_runtime_file
    return 1
fi

source "$_grad363_runtime_file" || {
    unset _grad363_runtime_file
    return 1
}

unset _grad363_runtime_file
