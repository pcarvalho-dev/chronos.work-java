#!/bin/bash
# Script auxiliar para gerenciar Docker Compose
# Funciona com docker-compose ou docker compose

set -e

# Detecta qual comando usar
if command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE="docker-compose"
elif docker compose version &> /dev/null; then
    DOCKER_COMPOSE="docker compose"
else
    echo "❌ Erro: Docker Compose não está instalado!"
    echo "Instale o Docker Compose: https://docs.docker.com/compose/install/"
    exit 1
fi

# Cores para output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Função de ajuda
show_help() {
    echo -e "${BLUE}Chronos Work - Script de Gerenciamento Docker${NC}"
    echo ""
    echo "Uso: ./docker.sh [comando]"
    echo ""
    echo "Comandos disponíveis:"
    echo "  start     - Inicia os containers"
    echo "  stop      - Para os containers"
    echo "  restart   - Reinicia os containers"
    echo "  build     - Builda as imagens"
    echo "  rebuild   - Rebuild completo (clean + build + start)"
    echo "  logs      - Mostra os logs"
    echo "  status    - Mostra status dos containers"
    echo "  shell     - Acessa o shell do container da aplicação"
    echo "  db        - Acessa o PostgreSQL"
    echo "  clean     - Remove containers e volumes"
    echo "  help      - Mostra esta ajuda"
    echo ""
}

# Verifica se o .env existe
check_env() {
    if [ ! -f .env ]; then
        echo -e "${YELLOW}⚠️  Arquivo .env não encontrado!${NC}"
        echo "Copiando .env.example para .env..."
        cp .env.example .env
        echo -e "${GREEN}✅ Arquivo .env criado. Configure as variáveis antes de continuar.${NC}"
        exit 1
    fi
}

# Processa comando
case "${1:-help}" in
    start)
        check_env
        echo -e "${BLUE}🚀 Iniciando containers...${NC}"
        $DOCKER_COMPOSE up -d
        echo -e "${GREEN}✅ Containers iniciados!${NC}"
        echo -e "${BLUE}📡 Aplicação disponível em: http://localhost:8000${NC}"
        echo -e "${BLUE}📚 Documentação API em: http://localhost:8000/docs${NC}"
        ;;

    stop)
        echo -e "${BLUE}🛑 Parando containers...${NC}"
        $DOCKER_COMPOSE down
        echo -e "${GREEN}✅ Containers parados!${NC}"
        ;;

    restart)
        echo -e "${BLUE}🔄 Reiniciando containers...${NC}"
        $DOCKER_COMPOSE restart
        echo -e "${GREEN}✅ Containers reiniciados!${NC}"
        ;;

    build)
        check_env
        echo -e "${BLUE}🔨 Buildando imagens...${NC}"
        $DOCKER_COMPOSE build --no-cache
        echo -e "${GREEN}✅ Build concluído!${NC}"
        ;;

    rebuild)
        check_env
        echo -e "${BLUE}🔄 Rebuild completo...${NC}"
        echo -e "${YELLOW}Limpando containers antigos...${NC}"
        $DOCKER_COMPOSE down -v
        echo -e "${YELLOW}Buildando imagens...${NC}"
        $DOCKER_COMPOSE build --no-cache
        echo -e "${YELLOW}Iniciando containers...${NC}"
        $DOCKER_COMPOSE up -d
        echo -e "${GREEN}✅ Rebuild concluído!${NC}"
        echo -e "${BLUE}📡 Aplicação disponível em: http://localhost:8000${NC}"
        ;;

    logs)
        $DOCKER_COMPOSE logs -f "${2:-}"
        ;;

    status)
        echo -e "${BLUE}📊 Status dos containers:${NC}"
        $DOCKER_COMPOSE ps
        ;;

    shell)
        echo -e "${BLUE}💻 Acessando shell do container da aplicação...${NC}"
        $DOCKER_COMPOSE exec app sh
        ;;

    db)
        echo -e "${BLUE}🗄️  Acessando PostgreSQL...${NC}"
        $DOCKER_COMPOSE exec postgres psql -U postgres -d chronos_work
        ;;

    clean)
        echo -e "${YELLOW}⚠️  Esta operação removerá todos os containers, volumes e imagens!${NC}"
        read -p "Tem certeza? (s/N) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Ss]$ ]]; then
            echo -e "${BLUE}🧹 Limpando...${NC}"
            $DOCKER_COMPOSE down -v --rmi all --remove-orphans
            echo -e "${GREEN}✅ Limpeza concluída!${NC}"
        else
            echo -e "${YELLOW}Operação cancelada.${NC}"
        fi
        ;;

    help|--help|-h)
        show_help
        ;;

    *)
        echo -e "${RED}❌ Comando desconhecido: $1${NC}"
        echo ""
        show_help
        exit 1
        ;;
esac
