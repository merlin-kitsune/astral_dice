"""Locate the companion StarEngine checkout without crossing worktrees."""
import os
import subprocess


def starengine_root(repo):
    explicit = os.environ.get("STARENGINE_LIB_ROOT")
    if explicit:
        return os.path.abspath(explicit)
    ci = os.path.join(repo, ".ci", "StarEngine")
    if os.environ.get("GITHUB_ACTIONS") == "true" and os.path.isdir(ci):
        return ci
    try:
        branch = subprocess.run(["git", "-C", repo, "branch", "--show-current"],
                                capture_output=True, text=True, encoding="utf-8", check=True).stdout.strip()
    except (OSError, subprocess.CalledProcessError):
        branch = ""
    dev = branch == "multi-dev-next" or (branch != "multi-main"
                                         and os.path.basename(repo) == "astral_dice_multiloader-next")
    return os.path.join(os.path.dirname(repo), "starengine_next" if dev else "starengine")
