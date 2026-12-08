import SwiftUI
import ComposeApp

struct ContentView: UIViewControllerRepresentable {
    let incomingBuildLinks: IncomingBuildLinks

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(incomingBuildLinks: incomingBuildLinks)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
