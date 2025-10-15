package com.kishan.plugin;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

public class GenerateFlutterModuleAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;

        // Ask for module name
        String moduleName = Messages.showInputDialog(
                project,
                "Enter module name:",
                "Flutter Module Generator",
                Messages.getQuestionIcon()
        );

        if (moduleName == null || moduleName.trim().isEmpty()) {
            Messages.showWarningDialog(project, "Module name cannot be empty.", "Warning");
            return;
        }

        moduleName = moduleName.trim();

        VirtualFile baseDir = project.getBaseDir();
        try {
            // Locate lib directory
            VirtualFile libDir = baseDir.findChild("lib");
            if (libDir == null) {
                Messages.showErrorDialog(project, "No 'lib' folder found in project root.", "Error");
                return;
            }

            // Create module folder structure
            VirtualFile modulesDir = libDir.findChild("modules");
            if (modulesDir == null) {
                modulesDir = libDir.createChildDirectory(this, "modules");
            }

            VirtualFile moduleDir = modulesDir.createChildDirectory(this, moduleName);

            VirtualFile screensDir = moduleDir.createChildDirectory(this, "screens");
            VirtualFile controllerDir = moduleDir.createChildDirectory(this, "controller");
            VirtualFile bindingDir = moduleDir.createChildDirectory(this, "binding");

            // Generate template files
            createFile(screensDir, moduleName + "_screen.dart", getScreenTemplate(moduleName));
            createFile(controllerDir, moduleName + "_controller.dart", getControllerTemplate(moduleName));
            createFile(bindingDir, moduleName + "_binding.dart", getBindingTemplate(moduleName));

            Messages.showInfoMessage(project, "Module '" + moduleName + "' created successfully!", "Success");

        } catch (IOException ex) {
            Messages.showErrorDialog(project, "Error: " + ex.getMessage(), "Generation Failed");
        }
    }

    private void createFile(VirtualFile dir, String name, String content) throws IOException {
        VirtualFile file = dir.createChildData(this, name);
        file.setBinaryContent(content.getBytes());
    }

    // Templates
    private String getScreenTemplate(String module) {
        return """
        import 'package:flutter/material.dart';
        import 'package:get/get.dart';
        import '../controller/%s_controller.dart';

        class %sScreen extends StatelessWidget {
          final controller = Get.put(%sController());

          @override
          Widget build(BuildContext context) {
            return Scaffold(
              appBar: AppBar(title: Text('%s Screen')),
              body: Center(child: Text('Welcome to %s Module')),
            );
          }
        }
        """.formatted(module, capitalize(module), capitalize(module), capitalize(module), capitalize(module));
    }

    private String getControllerTemplate(String module) {
        return """
        import 'package:get/get.dart';

        class %sController extends GetxController {
          // TODO: Add your logic here
        }
        """.formatted(capitalize(module));
    }

    private String getBindingTemplate(String module) {
        return """
        import 'package:get/get.dart';
        import '../controller/%s_controller.dart';

        class %sBinding extends Bindings {
          @override
          void dependencies() {
            Get.lazyPut<%sController>(() => %sController());
          }
        }
        """.formatted(module, capitalize(module), capitalize(module), capitalize(module));
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
