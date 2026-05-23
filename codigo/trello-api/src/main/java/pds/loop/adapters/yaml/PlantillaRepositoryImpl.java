package pds.loop.adapters.yaml; // O el nombre de paquete que prefieras dentro de adapters

import java.io.IOException;
import java.io.InputStream;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.model.plantilla.PlantillaTablero;
import pds.loop.domain.ports.output.PlantillaRepository;

/*	
 * ADAPTADOR DE SALIDA  
 * LECTURA DE ARCHIVOS DE CONFIGURACIÓN
 */
@Repository
public class PlantillaRepositoryImpl implements PlantillaRepository {

	/*
	 * PROPIEDADES
	 */
	private final ObjectMapper yamlMapper;

	public PlantillaRepositoryImpl() {
		// Inicializamos el "motor" que lee YAML
		this.yamlMapper = new ObjectMapper(new YAMLFactory());
	}

	/*
	 * METODOS PLANTILLAS
	 */
	@Override
	public PlantillaTablero obtenerPlantilla(String nombreFichero) {
		try {
			InputStream is = getClass().getResourceAsStream("/templates/" + nombreFichero);
			
			if (is == null) {
				throw new EntidadNoEncontradaException("Archivo de plantilla no encontrado: " + nombreFichero);
			}
			
			// Transformamos el YAML directamente al modelo de dominio
			return yamlMapper.readValue(is, PlantillaTablero.class);
			
		} catch (IOException e) {
		    throw new IllegalStateException("Error técnico al leer la plantilla YAML: " + nombreFichero, e);
		}
	}
}