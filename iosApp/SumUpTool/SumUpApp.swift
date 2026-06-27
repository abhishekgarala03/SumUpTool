import SwiftUI
import Compose

@main
struct SumUpApp: App {

    init() {
        SharedBootstrap.startKoin()
    }

    var body: some Scene {
        WindowGroup {
            ComposeViewControllerRepresentable()
                .ignoresSafeArea(.all, edges: .all)
        }
    }
}

struct ComposeViewControllerRepresentable: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        return SharedAppKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}