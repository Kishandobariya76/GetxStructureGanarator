//package com.kishan.getxstructureganarator
//
//import com.intellij.openapi.actionSystem.AnAction
//import com.intellij.openapi.actionSystem.AnActionEvent
//import com.intellij.openapi.command.WriteCommandAction
//import com.intellij.openapi.ui.Messages
//import com.intellij.openapi.vfs.VfsUtil
//import com.intellij.openapi.vfs.VirtualFile
//
//class GenerateGetXAction : AnAction() {
//    override fun actionPerformed(e: AnActionEvent) {
//        val project = e.project ?: return
//        val basePath = project.basePath ?: return
//
//        val screenName = Messages.showInputDialog(
//            project,
//            "Enter Screen Name (e.g., Login)",
//            "Generate GetX Structure",
//            Messages.getQuestionIcon()
//        ) ?: return
//
//        val lower = screenName.lowercase()
//        val featurePath = "$basePath/lib/app/$screenName"
//
//        WriteCommandAction.runWriteCommandAction(project) {
//            val bindingDir = VfsUtil.createDirectories("$featurePath/binding")
//            val controllerDir = VfsUtil.createDirectories("$featurePath/controllers")
//            val screensDir = VfsUtil.createDirectories("$featurePath/screens")
//
//            fun createFile(dir: VirtualFile, name: String, text: String) {
//                val file = dir.findChild(name) ?: dir.createChildData(null, name)
//                VfsUtil.saveText(file, text)
//            }
//
//            createFile(bindingDir, "${lower}_binding.dart", bindingContent(screenName, lower))
//            createFile(controllerDir, "${lower}_controller.dart", controllerContent(screenName))
//            createFile(screensDir, "${lower}_view.dart", viewContent(screenName, lower))
//        }
//
//        Messages.showInfoMessage(project, "GetX structure for $screenName created ✅", "Success")
//    }
//
//    private fun bindingContent(screenName: String, lower: String) = """
//import 'package:get/get.dart';
//import '../controllers/${lower}_controller.dart';
//
//class ${screenName}Binding extends Bindings {
//  @override
//  void dependencies() {
//    Get.lazyPut<${screenName}Controller>(() => ${screenName}Controller());
//  }
//}
//""".trimIndent()
//
//    private fun controllerContent(screenName: String) = """
//import 'package:get/get.dart';
//
//class ${screenName}Controller extends GetxController {
//  // TODO: Implement ${screenName}Controller
//}
//""".trimIndent()
//
//    private fun viewContent(screenName: String, lower: String) = """
//import 'package:flutter/material.dart';
//import 'package:get/get.dart';
//import '../controllers/${lower}_controller.dart';
//
//class ${screenName}View extends GetView<${screenName}Controller> {
//  @override
//  Widget build(BuildContext context) {
//    return Scaffold(
//      appBar: AppBar(
//        title: Text('$screenName View'),
//        centerTitle: true,
//      ),
//      body: Center(
//        child: Text('$screenName Screen'),
//      ),
//    );
//  }
//}
//""".trimIndent()
//}
package com.kishan.getxstructureganarator

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile

class GenerateGetXAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // Get the folder the user selected in Project view
        val selectedFile: VirtualFile? = e.getData(CommonDataKeys.VIRTUAL_FILE)
        if (selectedFile == null || !selectedFile.isDirectory) {
            Messages.showErrorDialog(project, "Please select a folder in Project view", "Error")
            return
        }

        // Ask user for screen/feature name
        val screenName = Messages.showInputDialog(
            project,
            "Enter Screen Name (e.g., Login)",
            "Generate GetX Structure",
            Messages.getQuestionIcon()
        ) ?: return

        val lower = screenName.lowercase()
        val featurePath = "${selectedFile.path}/$screenName" // dynamic folder

        WriteCommandAction.runWriteCommandAction(project) {
            val bindingDir = VfsUtil.createDirectories("$featurePath/binding")
            val controllerDir = VfsUtil.createDirectories("$featurePath/controllers")
            val screensDir = VfsUtil.createDirectories("$featurePath/screens")

            fun createFile(dir: VirtualFile, name: String, text: String) {
                val file = dir.findChild(name) ?: dir.createChildData(null, name)
                VfsUtil.saveText(file, text)
            }

            createFile(bindingDir, "${lower}_binding.dart", bindingContent(screenName, lower))
            createFile(controllerDir, "${lower}_controller.dart", controllerContent(screenName))
            createFile(screensDir, "${lower}_view.dart", viewContent(screenName, lower))
        }

        Messages.showInfoMessage(project, "GetX structure for $screenName created ✅", "Success")
    }

    private fun bindingContent(screenName: String, lower: String) = """
import 'package:get/get.dart';
import '../controllers/${lower}_controller.dart';

class ${screenName}Binding extends Bindings {
  @override
  void dependencies() {
    Get.lazyPut<${screenName}Controller>(() => ${screenName}Controller());
  }
}
""".trimIndent()

    private fun controllerContent(screenName: String) = """
import 'package:get/get.dart';

class ${screenName}Controller extends GetxController {
  // TODO: Implement ${screenName}Controller
}
""".trimIndent()

    private fun viewContent(screenName: String, lower: String) = """
import 'package:flutter/material.dart';
import 'package:get/get.dart';
import '../controllers/${lower}_controller.dart';

class ${screenName}View extends GetView<${screenName}Controller> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('$screenName View'),
        centerTitle: true,
      ),
      body: Center(
        child: Text('$screenName Screen'),
      ),
    );
  }
}
""".trimIndent()
}
