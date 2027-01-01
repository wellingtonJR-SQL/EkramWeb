package br.com.ekram.validacao;

import br.com.ekram.excecao.ValidacaoException;

/**
 * Estratégia de validação de uma entidade (padrão Strategy).
 *
 * Os serviços dependem desta interface, e não de uma classe concreta:
 * novas regras podem ser criadas em novas classes sem alterar os serviços
 * (Princípio Aberto/Fechado e Inversão de Dependência).
 */
@FunctionalInterface
public interface Validador<T> {

    /**
     * @throws ValidacaoException com todas as mensagens de erro encontradas
     */
    void validar(T objeto);
}
