package pds.loop.domain.model.plantilla;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EtiquetaPlantillaTest {

	@Test
	void creacionYAcceso() {
		EtiquetaPlantilla e = new EtiquetaPlantilla("Urgente", "#F00");
		assertEquals("Urgente", e.nombre());
		assertEquals("#F00", e.color());
	}

}