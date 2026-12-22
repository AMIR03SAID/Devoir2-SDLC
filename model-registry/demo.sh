#!/bin/bash
B=http://localhost:8080/api; H='Content-Type: application/json'
U=$(curl -s -X POST $B/users -H "$H" -d '{"firstName":"Sara","lastName":"Alami","email":"sara@mail.com","title":"dr","location":{"timezone":"+7:00"}}' | tee /dev/stderr | jq -r .id); echo
curl -s -X PATCH $B/users/$U -H "$H" -d '{"organization":"UM6P"}'; echo
echo "--- email interdit"; curl -s -i -X PATCH $B/users/$U -H "$H" -d '{"email":"x@y.com"}' | sed -n '1p;$p'
M=$(curl -s -X POST $B/models -H "$H" -d "{\"name\":\"resnet50\",\"framework\":\"pytorch\",\"version\":\"1.0.0\",\"tags\":[\"vision\",\"cnn\"],\"owner\":$U}" | tee /dev/stderr | jq -r .id); echo
curl -s -X PATCH $B/models/$M -H "$H" -d '{"downloads":10}'; echo
echo "--- owner interdit"; curl -s -i -X PATCH $B/models/$M -H "$H" -d '{"owner":2}' | sed -n '1p;$p'
curl -s "$B/models?page=0&limit=5"; echo
curl -s $B/users/$U/models; echo
curl -s $B/tags; echo
curl -s $B/tags/vision/models; echo
E=$(curl -s -X POST $B/evaluations -H "$H" -d "{\"metric\":\"accuracy\",\"value\":0.93,\"author\":$U,\"model\":$M}" | tee /dev/stderr | jq -r .id); echo
echo "--- value > 1"; curl -s -i -X POST $B/evaluations -H "$H" -d "{\"metric\":\"accuracy\",\"value\":1.5,\"author\":$U,\"model\":$M}" | sed -n '1p;$p'
curl -s $B/evaluations; echo
curl -s $B/models/$M/evaluations; echo
curl -s $B/users/$U/evaluations; echo
curl -s -X DELETE $B/evaluations/$E; echo
echo "--- erreurs"
curl -s -i $B/users/abc | sed -n '1p;$p'; curl -s -i $B/users/99999 | sed -n '1p;$p'; curl -s -i $B/nimporte | sed -n '1p;$p'
curl -s -i -X POST $B/users -H "$H" -d '{bad json' | sed -n '1p;$p'
curl -s -X DELETE $B/users/$U; echo
curl -s -i $B/models/$M | sed -n '1p;$p'
