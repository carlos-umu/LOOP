package pds.loop;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import org.springframework.web.bind.annotation.RestController;

@AnalyzeClasses(packages = "pds.loop")
public class ArquitecturaHexagonalTest {

    // 1. REGLA BÁSICA: Nomenclatura de interfaces
    @ArchTest
    static final ArchRule ninguna_interfaz_acaba_en_impl = classes()
            .that().areInterfaces()
            .should().haveSimpleNameNotEndingWith("Impl");

    // 2. REGLA DE ARQUITECTURA: Hexagonal
    @ArchTest
    static final ArchRule codigo_respeta_arquitectura_hexagonal = layeredArchitecture()
            .consideringAllDependencies()
            // DEFINO LAS 3 CAPAS QUE HAY (NS SI FALTAN)
            .layer("Domain").definedBy("pds.loop.domain..")
            .layer("Application").definedBy("pds.loop.application..")
            .layer("Adapters").definedBy("pds.loop.adapters..")
            // El dominio no depende de nadie (solo es accedido por Aplicación y Adaptadores)
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Adapters")
            // La aplicación orquesta, por lo que los adaptadores acceden a ella
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Adapters")
            // Nadie debe depender de los adaptadores (son la capa más externa) pq spring se encarga de la inyeccion de dependencias 
            .whereLayer("Adapters").mayNotBeAccessedByAnyLayer();

    // To lo que sea un Repositorio debe estar en la capa de Adaptadores
    @ArchTest
    static final ArchRule repositorios_deben_estar_en_adaptadores = classes()
            .that().haveSimpleNameEndingWith("RepositoryImpl") // La clase que implementa el puerto
            .or().haveSimpleNameEndingWith("JpaRepository")   // La interfaz de Spring Data
            .should().resideInAPackage("..adapters..");



    @ArchTest
    static final ArchRule dtos_deben_acabar_en_dto = classes()
            .that().resideInAPackage("..dto..")
            .should().haveSimpleNameEndingWith("DTO");

    @ArchTest
    static final ArchRule controladores_solo_en_adaptadores = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().resideInAPackage("..adapters..");
}