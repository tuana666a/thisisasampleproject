#!/bin/bash

BASE_URL=http://localhost:8080
SYSTEM_ROOT_ACCOUNT_USERNAME=root
SYSTEM_ROOT_ACCOUNT_PASSWORD=12341234

echo login to get jwt
JWT=$(curl -X POST "$BASE_URL/api/public/system/login?isTokenOnly=1" -H "Content-Type: application/json" -d "{\"username\":\"$SYSTEM_ROOT_ACCOUNT_USERNAME\",\"password\":\"$SYSTEM_ROOT_ACCOUNT_PASSWORD\"}")
echo $JWT
echo

echo create headquarter root
HEADQUARTER_ROOT_ID=
HEADQUARTER_ROOT_CODE=root
HEADQUARTER_ROOT_NAME=root
HEADQUARTER_ROOT_ADDRESS=root

RESPONSE=$(curl -X POST "$BASE_URL/api/headquarters" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"data\":[{\"name\":\"$HEADQUARTER_ROOT_NAME\",\"code\":\"$HEADQUARTER_ROOT_CODE\",\"address\":\"$HEADQUARTER_ROOT_ADDRESS\"}]}")
echo $RESPONSE
echo

echo list headquarter root
RESPONSE=$(curl -X GET "$BASE_URL/api/headquarters?q=code==root" -H "Authorization: JWT $JWT")
echo $RESPONSE
echo

echo get headquarter root id
HEADQUARTER_ROOT_ID=$(echo $RESPONSE | grep --only-matching -E '"id":"(\w+)"' | sed 's/"//g' | cut -d: -f2)
echo $HEADQUARTER_ROOT_ID

if echo "$HEADQUARTER_ROOT_ID" | grep -E '^\w{24}$' >/dev/null; then
  echo "headquarter root id is ok"
else
  echo "some thing wrong with headquarter root id, re-check, exiting..."
  exit 1
fi
echo

echo create headquarter account root
HEADQUARTER_ACCOUNT_ROOT_ID=
HEADQUARTER_ACCOUNT_ROOT_USERNAME=root
HEADQUARTER_ACCOUNT_ROOT_NAME=root
HEADQUARTER_ACCOUNT_ROOT_PASSWORD=12341234
HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID=

RESPONSE=$(curl -X POST "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/account" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"username\":\"$HEADQUARTER_ACCOUNT_ROOT_USERNAME\",\"password\":\"$HEADQUARTER_ACCOUNT_ROOT_PASSWORD\",\"name\":\"$HEADQUARTER_ACCOUNT_ROOT_NAME\"}")
echo $RESPONSE
echo

echo list headquarter account root
RESPONSE=$(curl -X GET "$BASE_URL/api/headquarter-accounts?q=username==root" -H "Authorization: JWT $JWT")
echo $RESPONSE
echo

echo get headquarter account root id
HEADQUARTER_ACCOUNT_ROOT_ID=$(echo $RESPONSE | grep --only-matching -E '"id":"(\w+)"' | sed 's/"//g' | cut -d: -f2)
echo $HEADQUARTER_ACCOUNT_ROOT_ID

if echo "$HEADQUARTER_ACCOUNT_ROOT_ID" | grep -E '^\w{24}$' >/dev/null; then
  echo "headquarter root account id is ok"
else
  echo "some thing wrong with headquarter root account id, re-check, exiting..."
  exit 1
fi
echo

echo get headquarter account root headquarter id
HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID=$(echo $RESPONSE | grep --only-matching -E '"headquarterId":"(\w+)"' | sed 's/"//g' | cut -d: -f2)
echo $HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID

if echo "$HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID" | grep -E '^\w{24}$' >/dev/null; then
  echo "headquarter root account id is ok"
else
  echo "some thing wrong with headquarter root account id, re-check, exiting..."
  exit 1
fi
echo

if [ "$HEADQUARTER_ROOT_ID" = "$HEADQUARTER_ACCOUNT_ROOT_HEADQUARTER_ID" ]; then
  echo "headquarter root id is the same as headquarter account root headquarter id: OK"
else
  echo "headquarter root id is different from headquarter account root headquarter id"
  exit 1
fi
echo

echo update allow page codes
ALLOW_PAGE_CODES="/dashboard/general.view,/dashboard/device.view,/user/end-user.view,/user/end-user.detail,/user/end-user.active,/report/vehicle-in.view,/report/vehicle-in.detail,/report/registered-monthly-parking-card.view,/report/registered-monthly-parking-card.detail,/report/daily-revenues.view,/report/monthly-revenues.view,/report/parking-session.view,/report/parking-session.detail,/report/abnormal-history.view,/report/abnormal-history.detail,/parking-station.view,/parking-station.create,/parking-station.update,/parking-station.delete,/parking-station.detail,/parking-card.view,/parking-card.create,/parking-card.update,/parking-card.delete,/parking-card.detail,/parking-card.active,/service/parking-fee.update,/advertisement/simple-ad-manager.view,/advertisement/simple-ad-manager.create,/advertisement/simple-ad-manager.update,/advertisement/simple-ad-manager.delete,/notification.view,/notification.create,/notification.update,/notification.delete,/notification.pushSMS,/notification.pushImmediate,/gate.view,/gate.create,/gate.update,/gate.delete,/gate.detail,/device.view,/device.create,/device.update,/device.delete"

RESPONSE=$(curl -X PUT "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID/allow-page-codes" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"value\":\"$ALLOW_PAGE_CODES\"}")
echo $RESPONSE
echo

echo update default page code
DEFAULT_PAGE_CODE="/dashboard/general.view"

RESPONSE=$(curl -X PUT "$BASE_URL/api/headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID/default-page-code" \
  -H "Content-Type: application/json" \
  -H "Authorization: JWT $JWT" \
  -d "{\"value\":\"$DEFAULT_PAGE_CODE\"}")
echo $RESPONSE
echo

ACCOUNT_NAME_SPACE="headquarters/$HEADQUARTER_ROOT_ID/accounts/$HEADQUARTER_ACCOUNT_ROOT_ID"
PERMISSION_TYPE=1 # regex
ACTION=".*"
RESOURCE="headquarters.*"

echo get list permissions
RESPONSE=$(curl -X GET "$BASE_URL/api/permissions?q=accountNameSpace==$ACCOUNT_NAME_SPACE" -H "Authorization: JWT $JWT")
echo $RESPONSE
echo

if echo $RESPONSE | grep --fixed-strings "\"resource\":\"$RESOURCE\"" >/dev/null; then
  echo permission is existed, no need to add
else
  echo permission is missing, adding permission
  RESPONSE=$(curl -X POST "$BASE_URL/api/permissions" \
    -H "Content-Type: application/json" \
    -H "Authorization: JWT $JWT" \
    -d "{\"data\":[{\"accountNameSpace\":\"$ACCOUNT_NAME_SPACE\",\"accountId\":\"$HEADQUARTER_ACCOUNT_ROOT_ID\",\"action\":\"$ACTION\",\"resource\":\"$RESOURCE\",\"type\":$PERMISSION_TYPE}]}")
  echo $RESPONSE
  echo
fi
