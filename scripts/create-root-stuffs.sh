#!/bin/bash

# README: this script is doing:
# - create headquarters/root
# - create headquarter-accounts/root
# - update headquarter-accounts/root/allow-page-codes
# - update headquarter-accounts/root/default-page-code

# TODO: set these env variables before continue
# export BASE_URL=
# export SYSTEM_ROOT_ACCOUNT_USERNAME=
# export SYSTEM_ROOT_ACCOUNT_PASSWORD=
# export HEADQUARTER_ACCOUNT_ROOT_PASSWORD=

echo 1. login
JWT=$(curl -s -X POST "$BASE_URL/api/public/system/login?isTokenOnly=1" -H "Content-Type: application/json" -d "{\"username\":\"$SYSTEM_ROOT_ACCOUNT_USERNAME\",\"password\":\"$SYSTEM_ROOT_ACCOUNT_PASSWORD\"}")
echo $JWT
echo

echo 2. create headquarters/root
HEADQUARTER_ROOT_CODE=root
HEADQUARTER_ROOT_NAME=root
HEADQUARTER_ROOT_ADDRESS=root

RESPONSE=$(curl -s -X POST "$BASE_URL/api/headquarters" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"data\":[{\"name\":\"$HEADQUARTER_ROOT_NAME\",\"code\":\"$HEADQUARTER_ROOT_CODE\",\"address\":\"$HEADQUARTER_ROOT_ADDRESS\"}]}")
echo $RESPONSE
echo

echo 3. find headquarters/root
RESPONSE=$(curl -s -X GET "$BASE_URL/api/headquarters?q=code==root" -H "Authorization: JWT $JWT")
echo $RESPONSE
echo

echo 3.1 extract headquarters/root/id
HEADQUARTER_ROOT_ID=$(echo $RESPONSE | jq -r '.data[0].id')
echo $HEADQUARTER_ROOT_ID

if echo "$HEADQUARTER_ROOT_ID" | grep -E '^hq-\w{24}$' >/dev/null; then
  echo "headquarters/root/id is ok"
else
  echo "headquarters/root/id is NOT ok"
  echo "exiting..."
  exit 1
fi
echo

echo 4. create headquarter-accounts/root
HEADQUARTER_ACCOUNT_ROOT_USERNAME=root
HEADQUARTER_ACCOUNT_ROOT_NAME=root

RESPONSE=$(curl -s -X POST "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/account" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"username\":\"$HEADQUARTER_ACCOUNT_ROOT_USERNAME\",\"password\":\"$HEADQUARTER_ACCOUNT_ROOT_PASSWORD\",\"name\":\"$HEADQUARTER_ACCOUNT_ROOT_NAME\"}")
echo $RESPONSE
echo

echo 5. find headquarter-accounts/root
RESPONSE=$(curl -s -X GET "$BASE_URL/api/headquarter-accounts?q=username==root" -H "Authorization: JWT $JWT")
echo $RESPONSE
echo

echo 5.1 extract headquarter-accounts/root/id
HEADQUARTER_ACCOUNT_ROOT_ID=$(echo $RESPONSE | jq -r '.data[0].id')
echo $HEADQUARTER_ACCOUNT_ROOT_ID

if echo "$HEADQUARTER_ACCOUNT_ROOT_ID" | grep -E '^acc-\w{24}$' >/dev/null; then
  echo "headquarter-accounts/root/id is ok"
else
  echo "headquarter-accounts/root/id is NOT ok"
  echo "exiting..."
  exit 1
fi
echo

echo 5.2 extract headquarter-accounts/root/headquarterId
HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID=$(echo $RESPONSE | jq -r '.data[0].headquarterId')
echo $HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID

if echo "$HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID" | grep -E '^hq-\w{24}$' >/dev/null; then
  echo "headquarter-accounts/root/headquarterId is ok"
else
  echo "headquarter-accounts/root/headquarterId is NOT ok"
  echo "exiting..."
  exit 1
fi
echo

echo 6. check if headquarters/root/id == headquarter-accounts/root/headquarterId
if [ "$HEADQUARTER_ROOT_ID" = "$HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID" ]; then
  echo "headquarters/root/id == headquarter-accounts/root/headquarterId: OK"
else
  echo "headquarters/root/id != headquarter-accounts/root/headquarterId: NOT OK"
  exit 1
fi
echo

echo 7. update allow page codes
# ALLOW_PAGE_CODES="/dashboard/general.view,/dashboard/device.view,/user/end-user.view,/user/end-user.detail,/user/end-user.active,/report/vehicle-in.view,/report/vehicle-in.detail,/report/registered-monthly-parking-card.view,/report/registered-monthly-parking-card.detail,/report/daily-revenues.view,/report/monthly-revenues.view,/report/parking-session.view,/report/parking-session.detail,/report/abnormal-history.view,/report/abnormal-history.detail,/parking-station.view,/parking-station.create,/parking-station.update,/parking-station.delete,/parking-station.detail,/parking-card.view,/parking-card.create,/parking-card.update,/parking-card.delete,/parking-card.detail,/parking-card.active,/service/parking-fee.update,/advertisement/simple-ad-manager.view,/advertisement/simple-ad-manager.create,/advertisement/simple-ad-manager.update,/advertisement/simple-ad-manager.delete,/notification.view,/notification.create,/notification.update,/notification.delete,/notification.pushSMS,/notification.pushImmediate,/gate.view,/gate.create,/gate.update,/gate.delete,/gate.detail,/device.view,/device.create,/device.update,/device.delete"
ALLOW_PAGE_CODES="/dashboard/general,/user/allow-page-codes"

RESPONSE=$(curl -s -X PUT "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID/allow-page-codes" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"value\":\"$ALLOW_PAGE_CODES\"}")
echo $RESPONSE
echo

echo 8. update default page code
DEFAULT_PAGE_CODE="/dashboard/general"

RESPONSE=$(curl -s -X PUT "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID/default-page-code" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"value\":\"$DEFAULT_PAGE_CODE\"}")
echo $RESPONSE
echo

# TODO: update permissions

#ACCOUNT_NAME_SPACE="headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID"
#PERMISSION_TYPE=1 # regex
#ACTION=".*"
#RESOURCE="headquarters.*"
#
#echo get list permissions
#RESPONSE=$(curl -s -X GET "$BASE_URL/api/permissions?q=accountNameSpace==$ACCOUNT_NAME_SPACE" -H "Authorization: JWT $JWT")
#echo $RESPONSE
#echo
#
#if echo $RESPONSE | grep --fixed-strings "\"resource\":\"$RESOURCE\"" >/dev/null; then
#  echo permission is existed, no need to add
#else
#  echo permission is missing, adding permission
#  RESPONSE=$(curl -s -X POST "$BASE_URL/api/permissions" \
#    -H "Content-Type: application/json" \
#    -H "Authorization: JWT $JWT" \
#    -d "{\"data\":[{\"accountNameSpace\":\"$ACCOUNT_NAME_SPACE\",\"accountId\":\"$HEADQUARTER_ACCOUNT_ROOT_ID\",\"action\":\"$ACTION\",\"resource\":\"$RESOURCE\",\"type\":$PERMISSION_TYPE}]}")
#  echo $RESPONSE
#  echo
#fi
