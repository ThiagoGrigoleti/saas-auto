# Stack Tecnológica e Modelagem de Dados (Veículo)

## 1. Stack Tecnológica Ideal

**Recomendação:** Java (Spring Boot) + React (Next.js) + PostgreSQL + AWS.

### Backend: Java 17+ com Spring Boot 3
*   **Justificativa:**
    *   **Produtividade & Robustez:** O ecossistema Spring Boot (especialmente com as versões recentes 3.x) oferece um equilíbrio perfeito entre desenvolvimento rápido (com starters) e robustez para sistemas complexos.
    *   **Contexto Atual:** A equipe já possui serviços em Java (`lead-service`), o que reduz a curva de aprendizado e aproveita o código existente.
    *   **Integrações:** Java possui bibliotecas maduras e tipagem forte para lidar com integrações governamentais (DETRANs, SOAP, XML) e bancárias, comuns no setor automotivo brasileiro.

### Frontend: React (Next.js)
*   **Justificativa:**
    *   **Ecossistema:** É o padrão de mercado, facilitando contratações e uso de bibliotecas de UI ricas (MUI, Tailwind, AntDesign).
    *   **Performance:** Next.js permite Server-Side Rendering (SSR), o que é crucial se partes do sistema (como vitrine de carros) forem expostas publicamente para SEO.
    *   **Experiência do Usuário:** Permite criar interfaces SPA (Single Page Application) fluidas e rápidas, essenciais para a produtividade dos vendedores.

### Banco de Dados: PostgreSQL
*   **Justificativa:**
    *   **Flexibilidade Híbrida:** O suporte a **JSONB** é o diferencial chave. Permite modelar dados rígidos (Financeiro, Dados do Carro) com SQL tradicional, e dados variáveis (Opcionais, IDs de Integração, Metadados de Portais) como documentos JSON, sem precisar de um NoSQL separado (Mongo).
    *   **Confiabilidade:** ACID compliance é inegociável para o módulo financeiro e controle de estoque.

### Infraestrutura: AWS (Containers)
*   **Justificativa:**
    *   **Escalabilidade:** Uso de ECS (Fargate) ou EKS para orquestrar os microsserviços.
    *   **Gerenciamento:** RDS para o PostgreSQL tira a carga de manutenção do banco.

---

## 2. Modelagem de Dados: Entidade 'VEÍCULO'

Abaixo o Schema SQL sugerido para a tabela `vehicles` no PostgreSQL.

```sql
-- Habilitar extensão para UUID se necessário
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE vehicles (
    -- Identificadores
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL, -- CRÍTICO: Isolamento de dados por revenda (SaaS)
    
    -- Dados Básicos do Veículo
    plate VARCHAR(8) NOT NULL, -- Mercosul ou Antiga. Indexar para busca rápida.
    renavam VARCHAR(20), -- Pode ser nulo (0km ou importação em andamento)
    chassis VARCHAR(50),
    brand VARCHAR(100) NOT NULL, -- Ex: Honda
    model VARCHAR(100) NOT NULL, -- Ex: Civic
    version VARCHAR(100),        -- Ex: 2.0 EXL CVT
    year_manufacture INTEGER NOT NULL,
    year_model INTEGER NOT NULL,
    color VARCHAR(50),
    fuel_type VARCHAR(50),       -- Flex, Gasolina, Elétrico
    mileage INTEGER DEFAULT 0,   -- Quilometragem
    
    -- Dados Financeiros (DECIMAL para precisão monetária, nunca FLOAT)
    purchase_price DECIMAL(15, 2),
    selling_price DECIMAL(15, 2),
    expected_margin DECIMAL(15, 2), -- Margem esperada (R$)
    repair_costs DECIMAL(15, 2) DEFAULT 0.00, -- Custo acumulado de reparos
    
    -- Status e Controle
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE', -- Enum: AVAILABLE, RESERVED, SOLD, CONSIGNED
    availability_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Integrações e Mídia (Poder do JSONB)
    -- Armazena URLs das fotos. Mais performático que tabela 1:N para < 50 itens.
    photos JSONB DEFAULT '[]', 
    
    -- Armazena IDs externos de portais. Ex: {"olx": "ad_123", "webmotors": "998877"}
    -- Evita criar colunas "olx_id", "webmotors_id" que poluem a tabela.
    integration_data JSONB DEFAULT '{}', 
    
    -- Opcionais do veículo. Ex: ["Ar Condicionado", "Teto Solar"]
    options JSONB DEFAULT '[]',
    
    -- Auditoria
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uq_vehicles_plate_tenant UNIQUE (plate, tenant_id) -- Placa não pode duplicar NA MESMA LOJA
);

-- Índices Estratégicos
CREATE INDEX idx_vehicles_tenant ON vehicles(tenant_id); -- Todas as queries filtrarão por tenant
CREATE INDEX idx_vehicles_status ON vehicles(status); -- Filtros de estoque (Disponíveis vs Vendidos)
CREATE INDEX idx_vehicles_brand_model ON vehicles(brand, model); -- Busca textual
CREATE INDEX idx_vehicles_integration ON vehicles USING gin (integration_data); -- Permite buscar carro pelo ID da OLX/Webmotors instantaneamente
```

### Por que escolhi estes campos?

1.  **`tenant_id`**: Em um SaaS B2B, o isolamento de dados é a prioridade #1. Cada query deve filtrar por este ID.
2.  **`JSONB` para Integrações**: O maior pesadelo de revendas é integrar com múltiplos portais (OLX, Webmotors, MercadoLivre). Cada um tem seus IDs e status. Usar JSONB permite que o sistema evolua para novos portais sem precisar de `ALTER TABLE`.
3.  **`DECIMAL`**: Para evitar erros de arredondamento em cálculos financeiros (margem, comissão).
4.  **`plate` + `tenant_id` Unique**: Permite que lojas diferentes cadastrem o mesmo carro (ex: repasse entre lojas), mas impede duplicidade dentro da mesma loja.
