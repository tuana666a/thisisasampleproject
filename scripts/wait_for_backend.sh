#!/bin/sh

url=$1

if [ -z $url ]; then
    echo url is not set
    exit 1
fi

max_attempts=10
attempt=0

while [ $attempt -lt $max_attempts ]; do
    # Increment attempt counter
    attempt=$(( attempt + 1 ))

    # Send the curl request and capture the response
    response=$(curl -s -o /dev/null -w "%{http_code}" "$url")

    # Check if the response indicates a failure (e.g., HTTP status code is not 200)
    if [ "$response" != "200" ]; then
        echo "Failed to connect to $url Attempt $attempt of $max_attempts."
        # Sleep for 5 seconds before the next attempt
        sleep 5
    else
        echo "Successfully connected to $url"
        exit 0
    fi
done

# If all attempts failed, return exit code 1
echo "All $max_attempts attempts failed. Exiting."
exit 1