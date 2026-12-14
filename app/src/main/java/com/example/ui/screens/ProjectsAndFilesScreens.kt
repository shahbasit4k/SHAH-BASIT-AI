package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GeneratedFileEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectVersionEntity
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    selectedProjectId: String?,
    versions: List<ProjectVersionEntity>,
    onSelectProject: (String?) -> Unit,
    onContinueProject: (ProjectEntity) -> Unit,
    onRollbackVersion: (ProjectVersionEntity) -> Unit,
    onDeleteProject: (String) -> Unit,
    onOpenBuilder: () -> Unit,
    onOpenFilesForProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "پروژه‌های من و حافظه هوشمند",
                    subtitle = "تاریخچه، مدیریت نسخه‌ها، بازگشت به نسخه قبلی و ادامه پروژه‌های نیمه‌تمام"
                )
            }

            if (projects.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_projects_1797187895408),
                                contentDescription = "هنوز پروژه‌ای ساخته نشده است",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "هنوز پروژه‌ای نساخته‌اید",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "به صفحه اپ‌ساز بروید و تنها با یک پرامپت اولین اپلیکیشن خود را بسازید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenBuilder,
                                modifier = Modifier.testTag("empty_projects_go_builder_button")
                            ) {
                                Text("شروع ساخت اولین اپلیکیشن")
                            }
                        }
                    }
                }
            }

            items(projects, key = { it.id }) { project ->
                val isExpanded = selectedProjectId == project.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("project_card_${project.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = project.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${project.category} • نسخه v${project.currentVersion} • ${project.targetPlatform}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { onDeleteProject(project.id) },
                                modifier = Modifier.testTag("delete_project_${project.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف پروژه", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Text(
                            text = project.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onContinueProject(project) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("ادامه و ویرایش")
                            }
                            OutlinedButton(
                                onClick = { onOpenFilesForProject(project.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("فایل‌ها")
                            }
                        }

                        OutlinedButton(
                            onClick = { onSelectProject(if (isExpanded) null else project.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isExpanded) "بستن تاریخچه و جزئیات" else "جزئیات فنی و تاریخچه نسخه‌ها")
                        }

                        if (isExpanded) {
                            HorizontalDivider()
                            Text("معماری: ${project.architectureSummary}", style = MaterialTheme.typography.bodyMedium)
                            Text("دیتابیس: ${project.databaseSchemaSummary}", style = MaterialTheme.typography.bodyMedium)
                            Text("Backend و API: ${project.backendApiSummary}", style = MaterialTheme.typography.bodyMedium)
                            Text("امنیت: ${project.securityScore}/100 • تست‌ها: ${project.testsPassed}/${project.testsTotal}", style = MaterialTheme.typography.labelLarge)
                            Text("نسخه‌های ثبت‌شده:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            versions.forEach { ver ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("v${ver.versionNumber}: ${ver.changeNote}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (ver.versionNumber != project.currentVersion) {
                                        OutlinedButton(onClick = { onRollbackVersion(ver) }) {
                                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text("بازگشت")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeneratedFilesScreen(
    projects: List<ProjectEntity>,
    files: List<GeneratedFileEntity>,
    selectedProjectId: String?,
    onSelectProjectFilter: (String?) -> Unit,
    onExportProjectZip: (projectId: String, projectName: String, onUriReady: (Uri) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeProject = projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
    val filteredFiles = remember(files, activeProject?.id) {
        if (activeProject == null) files else files.filter { it.projectId == activeProject.id }
    }
    var expandedFileId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "فایل‌های تولیدشده و خروجی واقعی",
                    subtitle = "بررسی سورس کدها، گزارش امنیتی، آمادگی Google Play / App Store و دانلود بسته ZIP"
                )
            }

            if (activeProject != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "پروژه فعال: ${activeProject.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeProject.storeReadinessSummary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = "امتیاز امنیت: ${activeProject.securityScore}/100 (اسکن بدافزار و کلیدها بدون گزارش جعلی)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "آمادگی Google Play & App Store: Privacy Policy و ساختار سورس تولید شده است",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Button(
                                onClick = {
                                    onExportProjectZip(activeProject.id, activeProject.name) { uri ->
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/zip"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "ذخیره یا اشتراک بسته سورس ZIP"))
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("export_zip_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null)
                                Spacer(Modifier.size(8.dp))
                                Text("تولید و اشتراک بسته واقعی سورس (ZIP)")
                            }
                        }
                    }
                }
            }

            if (projects.size > 1) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        projects.take(3).forEach { prj ->
                            OutlinedButton(onClick = { onSelectProjectFilter(prj.id) }) {
                                Text(prj.name.take(16))
                            }
                        }
                    }
                }
            }

            if (filteredFiles.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "هنوز فایلی تولید نشده است. از بخش اپ‌ساز یک پروژه بسازید تا سورس کامل، دیتابیس و مستندات اینجا ظاهر شوند.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            items(filteredFiles, key = { it.id }) { file ->
                val expanded = expandedFileId == file.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("generated_file_card_${file.fileName}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.fileName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${file.relativePath} • ${file.formatTag} • ${file.sizeBytes} B",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText(file.fileName, file.content))
                                    Toast.makeText(context, "کد کپی شد", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "کپی محتوا")
                            }
                        }

                        Text(
                            text = "یادداشت امنیتی: ${file.securityNotes}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        OutlinedButton(
                            onClick = { expandedFileId = if (expanded) null else file.id },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (expanded) "بستن پیش‌نمایش کد" else "مشاهده کد و محتوا")
                        }

                        if (expanded) {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = file.content,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
