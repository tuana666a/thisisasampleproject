#!/bin/bash

# README: this script is doing:
# - create headquarters/root

# TODO: set these env variables before continue
# export BASE_URL=
# export SYSTEM_ROOT_ACCOUNT_USERNAME=
# export SYSTEM_ROOT_ACCOUNT_PASSWORD=


echo 1. login
JWT=$(curl -X POST "$BASE_URL/api/public/system/login?isTokenOnly=1" -H "Content-Type: application/json" -d "{\"username\":\"$SYSTEM_ROOT_ACCOUNT_USERNAME\",\"password\":\"$SYSTEM_ROOT_ACCOUNT_PASSWORD\"}")
echo $JWT
echo

echo 2. create headquarters/root
HEADQUARTER_ROOT_CODE=root
HEADQUARTER_ROOT_NAME=root
HEADQUARTER_ROOT_ADDRESS=root

RESPONSE=$(curl -X POST "$BASE_URL/api/headquarters" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"data\":[{\"name\":\"$HEADQUARTER_ROOT_NAME\",\"code\":\"$HEADQUARTER_ROOT_CODE\",\"address\":\"$HEADQUARTER_ROOT_ADDRESS\"}]}")
echo $RESPONSE
echo
