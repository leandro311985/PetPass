# 🐾 PetPass

**PetPass** é um aplicativo Android completo e moderno para gestão de saúde e identificação de pets. Ele centraliza em um só lugar o RG digital animal, carteirinha de vacinas, prontuário de exames, acompanhamento de peso, diário de momentos e lembretes de saúde com notificações.

---

## ✨ Funcionalidades Principais

- 🪪 **RG Digital Animal com Animação 3D Interativa**:
  - Cartão de RG com rotação 3D, efeito de inclinação ao toque, brilho holográfico iridescente dinâmico, selo oficial de autenticidade e padrão de fundo de segurança.
  - Compartilhamento em formato de Texto, Imagem (Alta Resolução) e PDF Oficial (Frente e Verso).
- 🚨 **Ficha de Emergência Rápida**:
  - Modal de emergência acionado ao tocar no QR Code com exibição de tipo sanguíneo 🩸, alergias/cuidados especiais ⚠️, microchip, RGA e botão de discagem rápida para ligar para o tutor 📞.
- 📖 **Diário do Pet & Linha do Tempo (Pet Journal)**:
  - Registro de momentos marcantes (primeiro dia em casa, aniversário, cirurgias, banho & tosa, viagens) com fotos, datas, descrições e linha do tempo visual.
- 💉 **Carteirinha de Vacinas & Exames**:
  - Histórico completo de aplicação com datas de retorno e lembretes configuráveis.
- 📈 **Acompanhamento de Peso**:
  - Histórico e evolução de peso com cálculo de idade e fase de vida (Filhote, Adulto, Idoso).
- 🔔 **Notificações Locais de Saúde**:
  - Notificações automáticas do sistema no celular para lembretes de vacinas e exames a vencer.
- 📦 **Backup & Restauração Local (ZIP/JSON)**:
  - Exportação e importação de backup completo (`.petpass`) contendo todos os dados e fotos do aplicativo para fácil migração entre dispositivos sem necessidade de servidores externos.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: Kotlin (100%)
- **UI Framework**: Jetpack Compose com Material Design 3 (M3)
- **Persistência de Dados**: Room Database (com migrações automáticas `MIGRATION_1_2` a `MIGRATION_8_9`)
- **Carregamento de Imagens**: Coil Async Image
- **Navegação**: Navigation Compose
- **Notificações**: CareReminderScheduler (AlarmManager & NotificationManager)
- **Geração de QR Code**: ZXing Core
- **Injeção de Dependências**: Contêiner Manual (`PetPassContainer`)

---

## 📋 Requisitos do Sistema

- **Android Studio**: Ladybug / Meerkat ou superior.
- **JDK**: 17 ou superior.
- **Compile SDK**: 37.
- **Min SDK**: 24 (Android 7.0+).

---

## 🚀 Compilação e Testes

Executar os testes unitários e compilar o APK de desenvolvimento:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

O APK de debug será gerado em: `app/build/outputs/apk/debug/app-debug.apk`.

---

## 📦 Backup & Restauração (.petpass)

O aplicativo possui um sistema de backup offline no ícone 💾 da barra superior da Home:
- **Exportar**: Compacta o banco de dados em JSON + pasta de fotos em um único arquivo `.petpass` via Storage Access Framework.
- **Importar**: Descompacta o arquivo `.petpass` e restaura automaticamente todos os registros e imagens no dispositivo.

---

## 🔑 Gerar Bundle de Release (Play Store)

O identificador do aplicativo é `com.leandro.petpass`. Para compilar o Android App Bundle (`.aab`) assinado para a Google Play Console:

1. Gere a chave de upload (caso não possua):
```bash
keytool -genkeypair -v \
  -keystore petpass-upload.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias petpass-upload
```

2. Configure as credenciais no seu `~/.gradle/gradle.properties`:
```properties
PETPASS_STORE_FILE=/caminho/seguro/petpass-upload.jks
PETPASS_STORE_PASSWORD=sua-senha-do-keystore
PETPASS_KEY_ALIAS=petpass-upload
PETPASS_KEY_PASSWORD=sua-senha-da-chave
```

3. Gere o AAB de release:
```bash
./gradlew testDebugUnitTest bundleRelease
```

O AAB final será gerado em: `app/build/outputs/bundle/release/app-release.aab`.

---

## 📄 Licença & Política de Privacidade

Para consultar os termos e a política de privacidade do aplicativo, acesse [docs/index.md](docs/index.md).
