package com.sprint.mopl.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 패키지 경계 규칙. 도메인 간 규칙은 이벤트 스토밍·ERD로 구조를 확정한 뒤 추가한다. */
class ArchitectureTest {

    private static final String ROOT = "com.sprint.mopl";

    @Test
    @DisplayName("global은 도메인 패키지에 의존하지 않는다")
    void globalDoesNotDependOnDomainPackages() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(ROOT);

        noClasses()
                .that()
                .resideInAPackage(ROOT + ".global..")
                .should()
                .dependOnClassesThat(resideInAPackage(ROOT + "..").and(resideOutsideOfPackage(ROOT + ".global..")))
                .check(classes);
    }
}
