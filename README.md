# 🇧🇷 Histórias das Cidades do Brasil

![Java](https://img.shields.io/badge/Java-17%20%2B%20Spring%20Boot-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![React](https://img.shields.io/badge/React-18%20%2B%20Vite-61DAFB?style=for-the-badge&logo=react&logoColor=000)
![SQLite](https://img.shields.io/badge/SQLite-Embutido-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose%20Ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)

Uma **enciclopédia colaborativa open-source** para pesquisar, preservar e catalogar aos poucos as **histórias, origens, curiosidades, marcos históricos e relatos de moradores** de todas as cidades do Brasil!

---

## ✨ Funcionalidades

- 🗺️ **Filtro por Região e Busca** — navegue pelas 5 regiões do Brasil (`Norte`, `Nordeste`, `Centro-Oeste`, `Sudeste`, `Sul`) ou busque por cidade/UF.
- 📖 **Acervo Histórico Inicial** — já nasce com cidades históricas representativas das 5 regiões (Ouro Preto, Salvador, Manaus, Cidade de Goiás, Gramado e Olinda).
- ✍️ **Colaboração Aberta** — qualquer pessoa pode **catalogar uma nova cidade brasileira** ou **adicionar relatos, lendas e memórias** em cidades já existentes.

---

## 🚀 Como Iniciar

### Opção 1: Docker Compose (1 comando)

```bash
git clone https://github.com/danieldneto/cidades-historias-brasil.git
cd cidades-historias-brasil
docker compose up --build
```
Acesse: **`http://localhost:8080`**

### Opção 2: Desenvolvimento Local

```bash
# Terminal 1 — Backend Java (porta 8080)
cd backend && mvn spring-boot:run

# Terminal 2 — Frontend React + Vite (porta 5173)
cd frontend && npm install && npm run dev
```
Acesse: **`http://localhost:5173`**
