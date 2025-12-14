# Guia de Testes - Chronos.work

Este documento descreve a estrutura de testes do projeto e como executá-los.

## Estrutura de Testes

Os testes estão organizados em `src/test/java/com/chronoswork/controllers/` e seguem o padrão:

- **AuthControllerTest**: Testa todos os endpoints de autenticação
- **TimeLogControllerTest**: Testa todos os endpoints de controle de ponto
- **ManagerControllerTest**: Testa todos os endpoints de gestão
- **AuditControllerTest**: Testa todos os endpoints de auditoria
- **HealthControllerTest**: Testa o endpoint de health check

## Executando os Testes

### Executar todos os testes

```bash
mvn test
```

### Executar testes de um controller específico

```bash
mvn test -Dtest=AuthControllerTest
mvn test -Dtest=TimeLogControllerTest
mvn test -Dtest=ManagerControllerTest
mvn test -Dtest=AuditControllerTest
mvn test -Dtest=HealthControllerTest
```

### Executar um teste específico

```bash
mvn test -Dtest=AuthControllerTest#testLogin_Success
```

### Executar testes com cobertura

```bash
mvn test jacoco:report
```

O relatório de cobertura será gerado em `target/site/jacoco/index.html`

## Cobertura de Testes

### AuthController (10 testes)
- ✅ Login com sucesso
- ✅ Login com credenciais inválidas
- ✅ Login com usuário não encontrado
- ✅ Registro de gestor
- ✅ Registro de funcionário
- ✅ Refresh token
- ✅ Logout
- ✅ Obter perfil
- ✅ Upload de foto
- ✅ Recuperação de senha
- ✅ Reset de senha

### TimeLogController (8 testes)
- ✅ Check-in com sucesso
- ✅ Check-in quando já está logado
- ✅ Check-out com sucesso
- ✅ Listar registros de ponto
- ✅ Lançamento manual de check-in
- ✅ Lançamento manual de check-out
- ✅ Aprovar lançamento manual
- ✅ Rejeitar lançamento manual
- ✅ Listar pendentes de aprovação

### ManagerController (8 testes)
- ✅ Obter empresa
- ✅ Atualizar empresa
- ✅ Criar convite
- ✅ Listar convites
- ✅ Cancelar convite
- ✅ Listar funcionários
- ✅ Listar pendentes de aprovação
- ✅ Aprovar funcionário
- ✅ Rejeitar funcionário

### AuditController (5 testes)
- ✅ Obter histórico de auditoria
- ✅ Obter histórico sem empresa associada
- ✅ Obter configuração de auditoria
- ✅ Atualizar configuração de auditoria
- ✅ Listar campos disponíveis

### HealthController (1 teste)
- ✅ Health check

## Tecnologias Utilizadas

- **JUnit 5**: Framework de testes
- **Mockito**: Mocking de dependências
- **Spring Boot Test**: Suporte para testes Spring
- **H2 Database**: Banco de dados em memória para testes

## Configuração de Testes

As configurações de teste estão em `src/test/resources/application-test.properties`:

- Banco de dados H2 em memória
- Flyway desabilitado
- Secrets de teste configurados
- Cloudinary mockado

## Boas Práticas

1. **Isolamento**: Cada teste é independente e não depende de outros
2. **Mocking**: Todas as dependências externas são mockadas
3. **Nomenclatura**: Testes seguem o padrão `testMethodName_Scenario`
4. **Assertions**: Uso de assertions claras e específicas
5. **Verificação**: Verificação de chamadas de métodos mockados quando necessário

## Adicionando Novos Testes

Ao adicionar novos endpoints ou funcionalidades:

1. Adicione testes para o caso de sucesso
2. Adicione testes para casos de erro (validações, exceções)
3. Adicione testes para casos de borda
4. Mantenha a cobertura acima de 80%

## Exemplo de Teste

```java
@Test
void testMethodName_Success() {
    // Arrange
    when(mockRepository.findById(anyLong())).thenReturn(Optional.of(testEntity));
    
    // Act
    ResponseEntity<?> response = controller.method(request, authentication);
    
    // Assert
    assertEquals(200, response.getStatusCode().value());
    verify(mockRepository, times(1)).save(any(Entity.class));
}
```
