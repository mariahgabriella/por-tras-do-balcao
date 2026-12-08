# Regras do R8 para o build release.

# O mapeamento com o Firestore é manual (sem toObject). Este keep é uma segurança a mais.
-keep class com.example.portrasdobalcao.data.firebase.dto.** { *; }

# Login com Google: o Credential Manager carrega estas classes por reflexão.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
