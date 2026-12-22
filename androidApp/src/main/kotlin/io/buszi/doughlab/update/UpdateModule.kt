package io.buszi.doughlab.update

import android.content.pm.ApplicationInfo
import io.buszi.doughlab.core.model.update.AppUpdater
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val updateModule = module {
    single {
        val context = androidContext()
        GitHubAppUpdater(
            client = GitHubReleaseClient(),
            downloader = ApkDownloader(context),
            timeCalculator = get(),
            currentVersionCode = context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode,
            isEnabled = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0,
        )
    } bind AppUpdater::class
}
