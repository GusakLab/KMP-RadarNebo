#!/bin/sh
# Writes ClientConfig.plist into the widget's bundle: the server and access key from client.properties at the repo
# root, which the app gets as ClientConfig.kt. The widget ships in the App Store builds (iOS and Mac App Store), which
# use the ios.* entries, so it takes those; a blank or missing one falls back to the plain entry, as
# -PclientProfile=ios does for the app. Without the file, both are blank: the widget then uses the deployed server and
# sends no key.
#
# Only plain `key=value` lines are read. The key never goes to the build log.
set -eu

properties="$SRCROOT/../../client.properties"
output="$TARGET_BUILD_DIR/$UNLOCALIZED_RESOURCES_FOLDER_PATH/ClientConfig.plist"

# The value of $1 in client.properties, trimmed; empty when the file or the entry is missing.
property() {
    [ -f "$properties" ] || return 0
    sed -n "s/^[[:space:]]*$1[[:space:]]*=[[:space:]]*//p" "$properties" | head -n 1 | sed 's/[[:space:]]*$//'
}

# The ios.* value of $1, or the plain one when that is blank.
profile_property() {
    value=$(property "ios\\.$1")
    [ -n "$value" ] || value=$(property "$1")
    printf '%s' "$value"
}

url=$(profile_property 'server\.url')
key=$(profile_property 'server\.accessKey')

mkdir -p "$(dirname "$output")"
rm -f "$output"
plutil -create xml1 "$output"
plutil -insert ServerURL -string "$url" "$output"
plutil -insert AccessKey -string "$key" "$output"
if [ -n "$key" ]; then
    echo "ClientConfig.plist: server $url, with an access key"
else
    echo "ClientConfig.plist: server ${url:-(default)}, no access key"
fi
