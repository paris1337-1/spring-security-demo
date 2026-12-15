import re, sys

def next_version(tag, message):
    match = re.fullmatch(r"v(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)", tag)
    if not match:
        raise ValueError("Invalid release tag: " + tag)
    major, minor, patch = map(int, match.groups())
    subject = message.splitlines()[0] if message.splitlines() else ""
    if re.search(r"BREAKING[ -]CHANGE:", message, re.I) or re.match(r"^[\w-]+(?:\([^)]*\))?!:", subject):
        major, minor, patch, kind = major+1, 0, 0, "MAJOR"
    elif re.match(r"^feat(?:\([^)]*\))?:", subject):
        minor, patch, kind = minor+1, 0, "MINOR"
    else:
        patch, kind = patch+1, "PATCH"
    return f"v{major}.{minor}.{patch}", kind

if __name__ == "__main__":
    version, kind = next_version(sys.argv[1], sys.argv[2])
    print(version, kind)
