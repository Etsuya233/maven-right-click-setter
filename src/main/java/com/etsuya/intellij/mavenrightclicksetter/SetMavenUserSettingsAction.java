package com.etsuya.intellij.mavenrightclicksetter;

import com.intellij.ide.projectView.impl.nodes.PsiFileNode;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.PlatformCoreDataKeys;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.pom.Navigatable;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileSystemItem;
import org.jetbrains.idea.maven.project.MavenWorkspaceSettingsComponent;

/**
 * An IntelliJ action that sets the selected XML file as the Maven User Settings File.
 */
public class SetMavenUserSettingsAction extends AnAction {

    private static final Logger LOG = Logger.getInstance(SetMavenUserSettingsAction.class);

    private static VirtualFile getVirtualFile(AnActionEvent e) {
        // Standard keys (work in EditorPopupMenu)
        VirtualFile file = e.getData(CommonDataKeys.VIRTUAL_FILE);
        if (file != null) return file;

        VirtualFile[] files = e.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY);
        if (files != null && files.length == 1) return files[0];

        // Platform keys
        file = e.getData(PlatformCoreDataKeys.VIRTUAL_FILE);
        if (file != null) return file;

        files = e.getData(PlatformCoreDataKeys.VIRTUAL_FILE_ARRAY);
        if (files != null && files.length == 1) return files[0];

        // PSI keys
        VirtualFile psiResult = fromPsi(e.getData(CommonDataKeys.PSI_FILE));
        if (psiResult != null) return psiResult;

        psiResult = fromPsiElement(e.getData(CommonDataKeys.PSI_ELEMENT));
        if (psiResult != null) return psiResult;

        // Navigatable (single)
        Navigatable nav = e.getData(CommonDataKeys.NAVIGATABLE);
        if (nav != null) {
            VirtualFile navResult = fromNavigatable(nav);
            if (navResult != null) return navResult;
        }

        // Navigatable array (used in ProjectViewPopupMenu)
        Navigatable[] navArr = e.getData(CommonDataKeys.NAVIGATABLE_ARRAY);
        if (navArr != null && navArr.length == 1) {
            VirtualFile navResult = fromNavigatable(navArr[0]);
            if (navResult != null) return navResult;
        }

        return null;
    }

    private static VirtualFile fromPsi(PsiFile psiFile) {
        return psiFile != null ? psiFile.getVirtualFile() : null;
    }

    private static VirtualFile fromPsiElement(PsiElement element) {
        if (element == null) return null;
        if (element instanceof PsiFile) return ((PsiFile) element).getVirtualFile();
        if (element instanceof PsiDirectory) return ((PsiDirectory) element).getVirtualFile();
        if (element instanceof PsiFileSystemItem) return ((PsiFileSystemItem) element).getVirtualFile();
        PsiFile containingFile = element.getContainingFile();
        if (containingFile != null) return containingFile.getVirtualFile();
        return null;
    }

    private static VirtualFile fromNavigatable(Navigatable nav) {
        if (nav == null) return null;
        // Project View tree nodes (PsiFileNode wraps a PsiFile)
        if (nav instanceof PsiFileNode) {
            return ((PsiFileNode) nav).getVirtualFile();
        }
        // PsiElement family
        if (nav instanceof PsiFile) return ((PsiFile) nav).getVirtualFile();
        if (nav instanceof PsiDirectory) return ((PsiDirectory) nav).getVirtualFile();
        if (nav instanceof PsiFileSystemItem) return ((PsiFileSystemItem) nav).getVirtualFile();
        if (nav instanceof PsiElement) {
            PsiFile containingFile = ((PsiElement) nav).getContainingFile();
            if (containingFile != null) return containingFile.getVirtualFile();
        }
        return null;
    }

    @Override
    public void update(AnActionEvent e) {
        VirtualFile file = getVirtualFile(e);

        boolean visible = file != null
                && !file.isDirectory()
                && "xml".equalsIgnoreCase(file.getExtension());

        e.getPresentation().setEnabledAndVisible(visible);
    }

    @Override
    public void actionPerformed(AnActionEvent e) {
        VirtualFile file = getVirtualFile(e);
        Project project = e.getProject();

        if (file == null || project == null) {
            return;
        }

        String filePath = file.getPath();

        try {
            MavenWorkspaceSettingsComponent settingsComponent =
                    MavenWorkspaceSettingsComponent.getInstance(project);
            settingsComponent.getSettings()
                    .getGeneralSettings()
                    .setUserSettingsFile(filePath);

            Notification notification = new Notification(
                    "Maven Settings",
                    "Maven User Settings File",
                    "Set to: " + filePath,
                    NotificationType.INFORMATION
            );
            Notifications.Bus.notify(notification, project);

            LOG.info("Maven user settings file set to: " + filePath);

        } catch (Exception ex) {
            LOG.error("Failed to set Maven user settings file", ex);

            Notification notification = new Notification(
                    "Maven Settings",
                    "Failed to Set Maven User Settings File",
                    ex.getMessage() != null ? ex.getMessage() : "Unknown error",
                    NotificationType.ERROR
            );
            Notifications.Bus.notify(notification, project);
        }
    }
}
