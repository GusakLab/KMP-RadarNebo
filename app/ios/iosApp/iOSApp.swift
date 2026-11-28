import FirebaseAnalytics
import FirebaseCore
import FirebaseCrashlytics
import SwiftUI
import WidgetKit

@main
struct iOSApp: App {
    @Environment(\.scenePhase) private var scenePhase

    init() {
        // GoogleService-Info.plist is gitignored. Without it the app runs with Firebase off.
        if Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil {
            FirebaseApp.configure()
            #if DEBUG
            // Only release builds report usage and crashes, so development runs stay out of the statistics.
            Analytics.setAnalyticsCollectionEnabled(false)
            Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(false)
            #endif
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
        // The home screen widget fetches on its own schedule; opening the app refreshes it at once, as on Android.
        // WidgetKit doesn't count reloads asked for while the app is in front against the widget's daily budget.
        .onChange(of: scenePhase) { _, phase in
            if phase == .active {
                WidgetCenter.shared.reloadAllTimelines()
            }
        }
    }
}
