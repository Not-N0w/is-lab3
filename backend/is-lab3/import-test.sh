TOKEN="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwidWlkIjoxLCJpYXQiOjE3OTc4NzgzMjEsInR5cGUiOiJhY2Nlc3MiLCJleHAiOjE3OTc4NzkyMjF9.ig-V6T4rmj1Br4M0gNaWY_Z8K0MW_KaAR9Y_GqJImGM"

ID="$(date +%s)-$(uuidgen)"
curl -sS -w '\nHTTP Status: %{http_code}\n' \
  http://localhost:18084/api/import \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@-;filename=import-$ID.yaml;type=application/yaml" <<EOF
labWorks:
  - name: "Lab $ID"
    coordinates:
      x: 10
      y: 20
    discipline:
      name: "Discipline $ID"
      practiceHours: 32
    description: "Test import $ID"
    difficulty: HARD
    minimalPoint: 25.0
    tunedInWorks: 3
EOF