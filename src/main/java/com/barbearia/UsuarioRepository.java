package com.barbearia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
    boolean existsByTelefone(String telefone);
    List<Usuario> findByRole(Role role);
    List<Usuario> findByRoleIn(Collection<Role> roles);

    @Modifying
    @Query("DELETE FROM Usuario u WHERE u.email <> :email")
    void deleteByEmailNot(@Param("email") String email);
}
