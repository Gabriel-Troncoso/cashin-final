import SwiftUI
import Shared

// Host inicial. Las pantallas financieras todavía se ejecutan en Android.
struct ContentView: View {
    var body: some View {
        VStack(spacing: 16) {
            Text("Cashin").font(.largeTitle)
            Text("Migración a iOS en curso")
            Text(Platform_iosKt.nombrePlataforma())
        }
    }
}
