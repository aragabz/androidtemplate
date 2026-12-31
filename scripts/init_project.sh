#!/bin/bash
# Creates a new project from this template. Asks for the package, project name and target path,
# or takes them as arguments (for scripts and CI):
#   ./scripts/init_project.sh [<package> <ProjectName> <target_path>]
# Runs on the macOS system bash (3.2): no associative arrays or ${var,,}.
# Run in "strict" mode: exit on error, unset var, or pipe failure.
set -euo pipefail

usage() {
    echo "Usage: ./scripts/init_project.sh [<package> <ProjectName> <target_path>]"
    echo "Run without arguments to be asked for each value."
    echo "Example: ./scripts/init_project.sh com.acme.notes Notes ~/AndroidProjects/Notes"
}

case "${1:-}" in
    -h | --help) usage; exit 0 ;;
esac
if [ "$#" -gt 3 ]; then
    usage >&2
    exit 1
fi

# Resolve template directory (parent of where this script lives)
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd -P )"
TEMPLATE_DIR="$( cd "$SCRIPT_DIR/.." && pwd -P )"
OLD_PACKAGE="com.aragabz.androidtemplate"

# Java and Kotlin hard keywords: none may be a package segment (Kotlin would need backticks, Java can't
# compile it at all, and R/BuildConfig are generated as Java).
KEYWORDS=" abstract as assert boolean break byte case catch char class const continue default do double
else enum extends false final finally float for fun goto if implements import in instanceof int interface
is long native new null object package private protected public return short static strictfp super switch
synchronized this throw throws transient true try typealias typeof val var void volatile when while "

# Each validator prints its problem to stderr and returns 1, or prints warnings and returns 0.
validate_package() {
    local pkg="$1" segment
    if [ -z "$pkg" ]; then
        echo "Package name must not be empty." >&2
        return 1
    fi
    if ! [[ "$pkg" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
        echo "Package name must have at least two dot-separated segments, each starting with a lowercase" >&2
        echo "letter and using only lowercase letters, digits and underscores (e.g. com.acme.notes)." >&2
        return 1
    fi
    if [ "${#pkg}" -gt 150 ]; then
        echo "Package name must be at most 150 characters (Google Play limit)." >&2
        return 1
    fi
    for segment in $(echo "$pkg" | tr '.' ' '); do
        case "$KEYWORDS" in
            *[[:space:]]"$segment"[[:space:]]*)
                echo "'$segment' is a Java/Kotlin keyword and can't be a package segment." >&2
                return 1
                ;;
        esac
    done
    case "$pkg" in
        android.* | java.* | javax.* | kotlin.* | kotlinx.* | dalvik.*)
            echo "Packages under android, java, javax, kotlin, kotlinx and dalvik are reserved." >&2
            return 1
            ;;
        "$OLD_PACKAGE")
            echo "That is the template's own package; choose your app's package." >&2
            return 1
            ;;
    esac
    case "$pkg" in
        com.example.* | com.android.* | com.google.*)
            echo "Warning: Google Play rejects apps whose ID starts with com.example, com.android or com.google." >&2
            echo "         Fine for a sample, but use a domain you own (reversed) for a real app." >&2
            ;;
    esac
    return 0
}

validate_project_name() {
    local name="$1"
    if [ -z "$name" ]; then
        echo "Project name must not be empty." >&2
        return 1
    fi
    if ! [[ "$name" =~ ^[A-Z][A-Za-z0-9]*$ ]]; then
        echo "Project name must be PascalCase: start with an uppercase letter, then letters and digits only," >&2
        echo "no spaces or symbols (e.g. Notes, MyCoolApp). It becomes class, theme and module names." >&2
        return 1
    fi
    if [ "${#name}" -lt 2 ] || [ "${#name}" -gt 30 ]; then
        echo "Project name must be 2 to 30 characters." >&2
        return 1
    fi
    if [ "$name" = "AndroidTemplate" ]; then
        echo "That is the template's own name; choose your project's name." >&2
        return 1
    fi
    return 0
}

validate_target() {
    local path="$1" parent
    if [ -z "$path" ]; then
        echo "Target path must not be empty." >&2
        return 1
    fi
    if [ -e "$path" ]; then
        echo "Target path already exists: $path. Choose a new path or delete the existing one." >&2
        return 1
    fi
    # Every rewrite runs inside the copy; refuse targets inside the template so it is never modified.
    # Resolve the nearest existing ancestor (symlinks included) before creating anything.
    parent="$path"
    while [ ! -d "$parent" ]; do
        parent="$(dirname "$parent")"
    done
    case "$( cd "$parent" && pwd -P )/" in
        "$TEMPLATE_DIR/"*)
            echo "Target path must be outside the template directory ($TEMPLATE_DIR)." >&2
            return 1
            ;;
    esac
    return 0
}

# ask <prompt> <default> <validator>: re-asks until the validator accepts the answer; sets ANSWER.
ask() {
    local prompt="$1" default="$2" validator="$3" reply
    while true; do
        if [ -n "$default" ]; then
            read -r -p "$prompt [$default]: " reply || { echo >&2; exit 1; }
            reply="${reply:-$default}"
        else
            read -r -p "$prompt: " reply || { echo >&2; exit 1; }
        fi
        # Trim surrounding whitespace and expand a leading ~ (read doesn't).
        reply="$(echo "$reply" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
        case "$reply" in
            "~") reply="$HOME" ;;
            "~/"*) reply="$HOME/${reply#"~/"}" ;;
        esac
        if "$validator" "$reply"; then
            ANSWER="$reply"
            return 0
        fi
        echo >&2
    done
}

NEW_PACKAGE="${1:-}"
NEW_PROJECT_NAME="${2:-}"
TARGET_PATH="${3:-}"
INTERACTIVE=false
[ -t 0 ] && INTERACTIVE=true

if [ "$#" -lt 3 ] && [ "$INTERACTIVE" = false ]; then
    echo "Error: no terminal to ask on; pass all three arguments." >&2
    usage >&2
    exit 1
fi

# Arguments are validated once (a bad one is an error); missing values are asked for until valid.
if [ -n "$NEW_PACKAGE" ]; then
    validate_package "$NEW_PACKAGE" || exit 1
else
    echo "Package name: the app's applicationId and Kotlin package, your domain reversed (e.g. com.acme.notes)."
    ask "Package name" "" validate_package
    NEW_PACKAGE="$ANSWER"
fi

if [ -n "$NEW_PROJECT_NAME" ]; then
    validate_project_name "$NEW_PROJECT_NAME" || exit 1
else
    echo "Project name: PascalCase, used for the Gradle project, theme and class names (e.g. Notes)."
    ask "Project name" "" validate_project_name
    NEW_PROJECT_NAME="$ANSWER"
fi

if [ -n "$TARGET_PATH" ]; then
    validate_target "$TARGET_PATH" || exit 1
else
    ask "Target path" "$(dirname "$TEMPLATE_DIR")/$NEW_PROJECT_NAME" validate_target
    TARGET_PATH="$ANSWER"
fi

echo
echo "--- Project Initialization ---"
echo "Template: $TEMPLATE_DIR"
echo "Target Path: $TARGET_PATH"
echo "New Project Name: $NEW_PROJECT_NAME"
echo "New Package: $NEW_PACKAGE"
echo "------------------------------"

if [ "$#" -lt 3 ]; then
    read -r -p "Create the project? [Y/n]: " CONFIRM || { echo >&2; exit 1; }
    case "$CONFIRM" in
        "" | [Yy] | [Yy][Ee][Ss]) ;;
        *) echo "Cancelled."; exit 1 ;;
    esac
fi

# 1. Create target directory and copy template
mkdir -p "$TARGET_PATH"
TARGET_DIR="$( cd "$TARGET_PATH" && pwd -P )"

echo "Copying template to target path..."
# Copy files excluding build artifacts, IDE/git metadata, local secrets, this script and the template's
# LICENSE (the new project picks its own; scripts/create_feature.sh is kept and rewritten for the new package).
EXCLUDES=(.git .gradle .idea .kotlin .vscode .DS_Store build bin captures .cxx .externalNativeBuild local.properties .env)
if command -v rsync >/dev/null 2>&1; then
    RSYNC_ARGS=()
    for pattern in "${EXCLUDES[@]}"; do
        RSYNC_ARGS+=("--exclude=$pattern")
    done
    rsync -a "${RSYNC_ARGS[@]}" --exclude='/scripts/init_project.sh' --exclude='/LICENSE' "$TEMPLATE_DIR/" "$TARGET_DIR/"
else
    cp -R "$TEMPLATE_DIR/." "$TARGET_DIR/"
    for pattern in "${EXCLUDES[@]}"; do
        find "$TARGET_DIR" -name "$pattern" -prune -exec rm -rf {} +
    done
    rm -f "$TARGET_DIR/scripts/init_project.sh" "$TARGET_DIR/LICENSE"
fi

cd "$TARGET_DIR"

# README.md and CLAUDE.md describe things the copy doesn't have (this script, the template's license and
# contribution policy): drop their template-only blocks.
for doc in README.md CLAUDE.md; do
    if [ -f "$doc" ]; then
        perl -0pi -e 's/^<!-- template-only[^\n]*-->\n.*?^<!-- \/template-only -->\n//msg' "$doc"
    fi
done

# 2. Rewrite file contents and paths.
# Order matters: the package in dotted (Kotlin) and slashed (source dirs, baseline profiles) form first,
# then the project name and the remaining lowercase "androidtemplate" (plugin ids, database name).
echo "Rewriting file contents and paths..."
export OLD_PACKAGE
export OLD_PROJECT_NAME="AndroidTemplate"
export NEW_PACKAGE NEW_PROJECT_NAME
export LAST_PART="${NEW_PACKAGE##*.}"

perl -e '
use strict;
use warnings;
use File::Find;
use File::Path qw(make_path);
use File::Basename qw(dirname);

my %e = %ENV;
my ($old_pkg, $new_pkg) = ($e{OLD_PACKAGE}, $e{NEW_PACKAGE});
(my $old_pkg_path = $old_pkg) =~ tr{.}{/};
(my $new_pkg_path = $new_pkg) =~ tr{.}{/};

sub rewrite {
    my ($s) = @_;
    $s =~ s/\Q$old_pkg\E/$new_pkg/g;
    $s =~ s/\Q$old_pkg_path\E/$new_pkg_path/g;
    $s =~ s/\Q$e{OLD_PROJECT_NAME}\E/$e{NEW_PROJECT_NAME}/g;
    $s =~ s/(?<![A-Za-z0-9])androidtemplate/$e{LAST_PART}/g;
    return $s;
}

# Renamed packages can change import order; re-sort each import block the way ktlint expects
# (ij_kotlin_imports_layout = *,java.**,javax.**,kotlin.**,^ in .editorconfig).
sub import_key {
    my ($line) = @_;
    (my $path = $line) =~ s/^import\s+|\s+$//g;
    my $group = $path =~ / as / ? 4 : $path =~ /^java\./ ? 1 : $path =~ /^javax\./ ? 2 : $path =~ /^kotlin\./ ? 3 : 0;
    return "$group $path";
}

sub sort_imports {
    my ($s) = @_;
    $s =~ s{((?:^import [^\n]*\n)+)}{
        my $block = $1;
        join "", sort { import_key($a) cmp import_key($b) } ($block =~ /^(import [^\n]*\n)/mg);
    }mge;
    return $s;
}

my @files;
find({ no_chdir => 1, wanted => sub { push @files, $File::Find::name if -f $_ && !-l $_ } }, ".");

for my $file (@files) {
    next if -B $file;
    open my $in, "<:raw", $file or die "read $file: $!";
    my $content = do { local $/; <$in> };
    close $in;
    my $updated = rewrite($content);
    next if $updated eq $content;
    $updated = sort_imports($updated) if $file =~ /\.kts?$/;
    open my $out, ">:raw", $file or die "write $file: $!";
    print $out $updated;
    close $out;
}

for my $file (@files) {
    my $target = rewrite($file);
    next if $target eq $file;
    die "Refusing to overwrite $target\n" if -e $target;
    make_path(dirname($target));
    rename $file, $target or die "rename $file -> $target: $!";
}

finddepth({ no_chdir => 1, wanted => sub { rmdir $_ if -d $_ } }, ".");
'
chmod +x scripts/*.sh 2>/dev/null || true

echo -e "\nProject successfully initialized at: $TARGET_DIR"
echo "Next steps:"
echo "1. cd $TARGET_DIR && git init"
echo "2. ./gradlew assembleDebug (or open the project in Android Studio and sync Gradle)"
echo "3. ./gradlew createModuleGraph to refresh the module graph in README.md"
echo "4. Update the intro and Screenshots in README.md for your app, and add a LICENSE if it needs one"
