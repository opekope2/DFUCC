package dev.opekope2.dfucc.buildscript.task

import com.palantir.javapoet.JavaFile
import com.palantir.javapoet.TypeSpec
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class AbstractCodegenTask : DefaultTask() {
    @get:Input
    abstract val `package`: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    init {
        outputDir.convention(project.layout.buildDirectory.dir("generated/$name"))
    }

    @TaskAction
    fun run() {
        JavaFile.builder(`package`.get(), generateType())
            .indent("    ")
            .build()
            .writeToFile(outputDir.asFile.get())
    }

    protected abstract fun generateType(): TypeSpec
}
