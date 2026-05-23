package pds.loop.domain.model.usuario;

class UsuarioTest {

    @org.junit.jupiter.api.Test
    void constructorYGettersSettersYEquals() {
        UsuarioId id = new UsuarioId("U1");
        Email email = Email.of("test@um.es");
        Usuario u = new Usuario(id, email, "Nombre");

        org.junit.jupiter.api.Assertions.assertEquals(id, u.getId());
        org.junit.jupiter.api.Assertions.assertEquals("test@um.es", u.getEmail());
        org.junit.jupiter.api.Assertions.assertEquals("Nombre", u.getNombre());

        u.setEmail("otro@um.es");
        u.setNombre("Nuevo");

        org.junit.jupiter.api.Assertions.assertEquals("otro@um.es", u.getEmail());
        org.junit.jupiter.api.Assertions.assertEquals("Nuevo", u.getNombre());

        Usuario u2 = new Usuario(new UsuarioId("U1"), Email.of("test@um.es"), "Otro");
        org.junit.jupiter.api.Assertions.assertEquals(u, u2);
    }
}
