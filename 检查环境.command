#!/bin/zsh
set -u

project_directory="${0:A:h}"
"$project_directory/scripts/check-env.zsh"
check_result=$?

if [[ -t 0 ]]; then
    print
    read -r "?按回车关闭窗口。"
fi

exit "$check_result"
