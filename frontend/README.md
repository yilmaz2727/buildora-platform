# Buildora Frontend

## Yerel çalıştırma

Backend `http://localhost:8080` üzerinde çalışırken:

```powershell
Copy-Item .env.example .env.local
npm.cmd install
npm.cmd run dev
```

API adresi `VITE_API_BASE_URL` ile yapılandırılır. Bu dosyaya parola, token veya başka bir gizli değer eklemeyin.

Production build kontrolü:

```powershell
npm.cmd run build
```
