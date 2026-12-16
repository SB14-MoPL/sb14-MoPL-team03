package com.sprint.mopl.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 패키지 경계 규칙.
 *
 * <ul>
 *   <li>모듈(도메인)끼리는 상대 모듈의 {@code api} 패키지만 참조한다.</li>
 *   <li>{@code domain}은 {@code application}·{@code adapter}에 의존하지 않는다.</li>
 *   <li>{@code application}은 {@code adapter}에 의존하지 않는다.</li>
 *   <li>{@code adapter.web}은 {@code adapter.infra}에 직접 의존하지 않는다.</li>
 *   <li>{@code global}은 업무 모듈에 의존하지 않는다.</li>
 *   <li>모듈 간 순환 의존을 금지한다.</li>
 * </ul>
 */
class ArchitectureTest {

    private static final String ROOT = "com.sprint.mopl";
    private static final List<String> MODULES =
            List.of("user", "auth", "content", "review", "playlist", "watch", "follow", "dm", "notification");

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(ROOT);
    }

    static List<String> modules() {
        return MODULES;
    }

    @ParameterizedTest(name = "{0} 모듈은 다른 모듈의 api 패키지 외에는 의존하지 않는다")
    @MethodSource("modules")
    void moduleDependsOnlyOnOtherModulesApi(String module) {
        DescribedPredicate<JavaClass> otherModuleNonApi = MODULES.stream()
                .filter(other -> !other.equals(module))
                .map(other -> resideInAPackage(ROOT + "." + other + "..")
                        .and(DescribedPredicate.not(resideInAPackage(ROOT + "." + other + ".api.."))))
                .reduce((a, b) -> a.or(b))
                .orElseThrow();

        noClasses()
                .that()
                .resideInAPackage(ROOT + "." + module + "..")
                .should()
                .dependOnClassesThat(otherModuleNonApi)
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("domain은 application·adapter에 의존하지 않는다")
    void domainIsIndependent() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".*.domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(ROOT + ".*.application..", ROOT + ".*.adapter..")
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("application은 adapter에 의존하지 않는다")
    void applicationDoesNotDependOnAdapter() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".*.application..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(ROOT + ".*.adapter..")
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("adapter.web은 adapter.infra에 직접 의존하지 않는다")
    void webDoesNotUseInfra() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".*.adapter.web..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(ROOT + ".*.adapter.infra..")
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("global은 업무 모듈에 의존하지 않는다")
    void globalDoesNotDependOnBusinessModules() {
        String[] modulePackages =
                MODULES.stream().map(m -> ROOT + "." + m + "..").toArray(String[]::new);

        noClasses()
                .that()
                .resideInAPackage(ROOT + ".global..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(modulePackages)
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("모듈 간 순환 의존이 없다")
    void noCyclesBetweenModules() {
        slices().matching(ROOT + ".(*)..")
                .should()
                .beFreeOfCycles()
                .allowEmptyShould(true)
                .check(classes);
    }
}
