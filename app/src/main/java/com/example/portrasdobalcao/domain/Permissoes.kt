package com.example.portrasdobalcao.domain

import com.example.portrasdobalcao.domain.model.Papel

/*
 * O que faz: diz o que cada papel pode fazer, seguindo a tabela de papéis do plano.
 * Por que existe: a regra fica em um lugar só; nenhuma tela compara o nome do papel.
 * O que quebra se sumir: as telas não sabem o que esconder.
 */

// Criar e editar produto, categoria, fornecedor e local; pedido de compra e inventário.
fun Papel.podeGerirCatalogo(): Boolean = this != Papel.FUNCIONARIO

// Corrigir o estoque à mão; a tabela do plano só libera entrada, saída, venda e transferência ao funcionário.
fun Papel.podeAjustarEstoque(): Boolean = this != Papel.FUNCIONARIO

// Ver preço de custo, margem e relatórios financeiros.
fun Papel.podeVerCusto(): Boolean = this != Papel.FUNCIONARIO

// Convidar, remover e mudar o papel de membros.
fun Papel.podeGerirEquipe(): Boolean = this == Papel.DONO

// Editar os dados da loja.
fun Papel.podeEditarLoja(): Boolean = this == Papel.DONO
