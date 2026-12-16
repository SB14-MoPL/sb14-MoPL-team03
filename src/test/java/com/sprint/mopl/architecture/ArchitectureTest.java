package com.sprint.mopl.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 패키지 경계 규칙.
 *
 * <p>도메인 간 상세 경계 규칙(api 외 참조 금지, 계층 의존 제한)은 이벤트 스토밍·ERD로 도메인 구조를 확정한 뒤 추가한다.
 */
class ArchitectureTest {

    private static final String ROOT = "com.sprint.mopl";

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(ROOT);
    }

    @Test
    @DisplayName("global은 도메인 패키지에 의존하지 않는다")
    void globalDoesNotDependOnDomainPackages() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".global..")
                .should()
                .dependOnClassesThat(resideInAPackage(ROOT + "..").and(resideOutsideOfPackage(ROOT + ".global..")))
                .check(classes);
    }

    @Test
    @DisplayName("최상위 패키지 간 순환 의존이 없다")
    void noCyclesBetweenTopLevelPackages() {
        slices().matching(ROOT + ".(*)..")
                .should()
                .beFreeOfCycles()
                .allowEmptyShould(true)
                .check(classes);
    }
}
