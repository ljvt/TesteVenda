package com.example.testevenda.database

object ScriptBanco {
    private var sb: StringBuilder? = null

    fun tbClientes(): String {
        sb = StringBuilder()
        sb!!.append("""
            CREATE TABLE TB_CLIENTES (
                ID    INTEGER PRIMARY KEY UNIQUE NOT NULL,
                NOME  TEXT
            );
        """.trimIndent())
        return sb.toString()
    }

    fun tbProdutos(): String {
        sb = StringBuilder()
        sb!!.append("""
            CREATE TABLE TB_PRODUTOS (
                ID       INTEGER PRIMARY KEY UNIQUE NOT NULL,
                NOME     TEXT,
                ESTOQUE  DOUBLE,
                PRECO    DOUBLE
            );
        """.trimIndent())
        return sb.toString()
    }

    fun tbPedidos(): String {
        sb = StringBuilder()
        sb!!.append("""
            CREATE TABLE TB_PEDIDOS (
                ID            INTEGER PRIMARY KEY UNIQUE NOT NULL,
                CLIENTE_ID    INTEGER,
                PAGAMENTO_ID  INTEGER,
                PRAZO_ID      INTEGER,
                DATA_PEDIDO   TEXT,
                VALOR_PEDIDO  DOUBLE,
                DESCONTO      DOUBLE,
                VALOR_COM_DESCONTO DOUBLE,
                FOREIGN KEY (CLIENTE_ID) REFERENCES TB_CLIENTES (ID),
                FOREIGN KEY (PAGAMENTO_ID) REFERENCES TB_PAGAMENTOS (ID),
                FOREIGN KEY (PRAZO_ID) REFERENCES TB_PRAZOS (ID)
            );
        """.trimIndent())
        return sb.toString()
    }

    fun tbItemPedido(): String {
        sb = StringBuilder()
        sb!!.append("""
            CREATE TABLE TB_ITEMS_PEDIDO (
            ID             INTEGER PRIMARY KEY UNIQUE NOT NULL,
            PEDIDO_ID      INTEGER,
            CLIENTE_ID     INTEGER,
            PRODUTO_ID     INTEGER,
            QUANTIDADE     DOUBLE,
            PRECO_UNITARIO DOUBLE,
            TOTAL          DOUBLE,
            FOREIGN KEY (PEDIDO_ID) REFERENCES TB_PEDIDOS (ID),
            FOREIGN KEY (CLIENTE_ID) REFERENCES TB_CLIENTES (ID),
            FOREIGN KEY (PRODUTO_ID) REFERENCES TB_PRODUTOS (ID)
            );
        """.trimIndent())
        return sb.toString()
    }

    fun tbPagamentos(): String {
        sb = StringBuilder()
        sb!!.append("""
             CREATE TABLE TB_PAGAMENTOS (
                 ID   INTEGER PRIMARY KEY UNIQUE NOT NULL,
                 NOME TEXT
             );
        """.trimIndent())
        return sb.toString()
    }

    fun tbProzos(): String {
        sb = StringBuilder()
        sb!!.append("""
            CREATE TABLE TB_PRAZOS (
                ID   INTEGER PRIMARY KEY UNIQUE NOT NULL,
                NOME TEXT
            );
        """.trimIndent())
        return sb.toString()
    }

}