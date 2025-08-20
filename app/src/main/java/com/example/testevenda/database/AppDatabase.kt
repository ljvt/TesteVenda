package com.example.testevenda.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSAO) {

    companion object {
        private var DB_NAME = "TESTEVENDA.DB"
        private var DB_VERSAO = 1

        @Volatile
        private var instance: AppDatabase? = null

        @JvmStatic
        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: AppDatabase(context).also { instance = it }
            }
        }

        /*fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: AppDatabase(context).also { instance = it }
            }*/
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(ScriptBanco.tbClientes())
        db?.execSQL(ScriptBanco.tbProdutos())
        db?.execSQL(ScriptBanco.tbPedidos())
        db?.execSQL(ScriptBanco.tbItemPedido())
        db?.execSQL(ScriptBanco.tbPagamentos())
        db?.execSQL(ScriptBanco.tbProzos())

        if (db != null) {
            insertPagamentos(db)
            insertPrazos(db)
        }
        //db?.execSQL("ALTER TABLE TB_PEDIDOS ADD COLUMN DESCONTO DOUBLE DEFAULT 0.0;")
        //db?.execSQL("ALTER TABLE TB_PEDIDOS ADD COLUMN VALOR_COM_DESCONTO DOUBLE DEFAULT 0.0;")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Implementa a lógica de upgrade do banco de dados aqui
        // Por exemplo:
        if (oldVersion < 2) {
            tbPedidosNova(db)
        }
        // Adicione outras atualizações conforme necessário para versões futuras
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    private fun insertPagamentos(db: SQLiteDatabase) {
        db.execSQL("INSERT INTO tb_pagamentos (nome) VALUES\n" +
                "('Dinheiro'),\n" +
                "('Cheque'),\n" +
                "('Cartão de Crédito'),\n" +
                "('Cartão de Débito'),\n" +
                "('Crédito de Loja'),\n" +
                "('Vale Alimentação'),\n" +
                "('Vale Refeição'),\n" +
                "('Vale Presente'),\n" +
                "('Vale Combustível'),\n" +
                "('Duplicata Mercantil'),\n" +
                "('Boleto Bancário'),\n" +
                "('Depósito Bancário'),\n" +
                "('Pagamento Instantâneo (PIX)'),\n" +
                "('Transferência Bancária'),\n" +
                "('Carteira Digital'),\n" +
                "('Programa de Fidelidade'),\n" +
                "('Cashback'),\n" +
                "('Crédito Virtual'),\n" +
                "('Outros');")
    }

    private fun insertPrazos(db: SQLiteDatabase) {
        db.execSQL("INSERT INTO tb_prazos (nome) VALUES\n" +
                "('Sem prazo'),\n" +
                "('30 dias'),\n" +
                "('30/60 dias'),\n" +
                "('30/60/90 dias')"
        )
    }

    private fun tbPedidosNova(db: SQLiteDatabase){
        //-- 1. Criar nova tabela sem a coluna DESCONTO
        db.execSQL("""
            CREATE TABLE TB_PEDIDOS_NOVA (
                ID            INTEGER PRIMARY KEY UNIQUE NOT NULL,
                CLIENTE_ID    INTEGER,
                DATA          TEXT,
                PAGAMENTO_ID  INTEGER,
                PRAZO_ID      INTEGER,
                VALOR_PEDIDO  DOUBLE DEFAULT 0.0,
                DESCONTO      DOUBLE DEFAULT 0.0,
                VALOR_COM_DESCONTO  DOUBLE,
                FOREIGN KEY (CLIENTE_ID) REFERENCES TB_CLIENTES(ID),
                FOREIGN KEY (PAGAMENTO_ID) REFERENCES TB_PAGAMENTOS(ID),
                FOREIGN KEY (PRAZO_ID) REFERENCES TB_PRAZOS(ID)
            );
        """.trimIndent())

        //-- 2. Copiar os dados da tabela antiga para a nova (sem a coluna DESCONTO)
        db.execSQL("""
            INSERT INTO TB_PEDIDOS_NOVA (ID, CLIENTE_ID, DATA, PAGAMENTO_ID, PRAZO_ID, VALOR_PEDIDO)
            SELECT ID, CLIENTE_ID, DATA, PAGAMENTO_ID, PRAZO_ID, TOTAL FROM TB_PEDIDOS;
        """.trimIndent())

        //-- 3. Deletar a tabela antiga
        db.execSQL("""
            DROP TABLE TB_PEDIDOS;
        """.trimIndent())

        //-- 4. Renomear a nova tabela
        db.execSQL("""
            ALTER TABLE TB_PEDIDOS_NOVA RENAME TO TB_PEDIDOS;
        """.trimIndent())
    }
}