package demo;
import com.tngtech.archunit.junit.*;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.RestController;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
@AnalyzeClasses(packages="demo",importOptions=ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
    @ArchTest static final ArchRule storageOnlyFromService = noClasses().that().resideOutsideOfPackages("..service..","..storage..").should().dependOnClassesThat().resideInAPackage("..storage..");
    @ArchTest
    static final ArchRule noReverse = noClasses()
            .that().resideInAnyPackage(
                    "..service..", "..storage..", "..model..")
            .should().dependOnClassesThat()
            .resideInAPackage("demo.web..");
    @ArchTest static final ArchRule noCycles = slices().matching("demo.(*)..").should().beFreeOfCycles();
    @ArchTest static final ArchRule dto = methods().that().areDeclaredInClassesThat().areAnnotatedWith(RestController.class).and().arePublic().should().notHaveRawReturnType(resideInAPackage("..model.."));
    @ArchTest static final ArchRule naming = classes().that().areAnnotatedWith(RestController.class).should().haveSimpleNameEndingWith("Controller").andShould().resideInAPackage("..web..");
    @ArchTest static final ArchRule v1Independent = noClasses().that().resideInAPackage("..web.v1..").should().dependOnClassesThat().resideInAPackage("..web.v2..");
    @ArchTest static final ArchRule v2Independent = noClasses().that().resideInAPackage("..web.v2..").should().dependOnClassesThat().resideInAPackage("..web.v1..");
    @ArchTest static final ArchRule storageNoService = noClasses().that().resideInAPackage("..storage..").should().dependOnClassesThat().resideInAPackage("..service..");
}
