package br.com.ifba.infrastructure.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

/**
 * Superclasse de todas as entidades do sistema: concentra o ID gerado
 * e a comparação entre entidades.
 *
 * <p>O {@code equals}/{@code hashCode} é feito pelo ID (e não por todos os campos,
 * como fazia o {@code @Data} do Lombok). Isso evita recursão infinita em
 * relacionamentos bidirecionais (ex.: {@code Monitor.alunos} ↔ {@code Aluno.monitor})
 * e faz com que o mesmo registro buscado duas vezes no banco seja considerado igual.</p>
 *
 * @author anriu
 */
@MappedSuperclass
@Getter
@Setter
public abstract class PersistenceEntity {

    /** Identificador gerado pelo banco a partir de uma sequência. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    /**
     * Duas entidades são iguais quando são da mesma classe e têm o mesmo ID.
     *
     * @param outro objeto comparado.
     * @return {@code true} se representam o mesmo registro.
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (outro == null || classeReal(this) != classeReal(outro)) {
            return false;
        }
        Long meuId = getId();
        return meuId != null && meuId.equals(((PersistenceEntity) outro).getId());
    }

    /**
     * @return hash baseado apenas na classe, coerente com o {@code equals}.
     */
    @Override
    public int hashCode() {
        // Constante por classe: não muda quando o ID é gerado no save.
        return classeReal(this).hashCode();
    }

    /** Ignora os proxies LAZY do Hibernate ao comparar classes. */
    private static Class<?> classeReal(Object objeto) {
        return objeto instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : objeto.getClass();
    }
}
