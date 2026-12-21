echo $(curl -s -X POST http://localhost:18084/api/auth/public/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}')
