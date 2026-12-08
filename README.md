# Positivo Lite — Android App Local para Dispositivos Positivo Conectada (Tuya)

Aplicativo Android nativo de alta performance ("Positivo Lite"), desenvolvido em **Jetpack Compose + Material3**, **Clean Architecture**, **MVI**, **Hilt DI** e **Room DB**, projetado para controlar localmente lâmpadas e smart plugs Positivo Conectada (protocolo Tuya Local v3.3, 100% offline, sem dependência de nuvem).

## 🚀 Arquitetura & Tecnologias
- **UI & Design**: Jetpack Compose, Material3, Dark/Light theme, animações fluidas.
- **Arquitetura**: Clean Architecture (Domain, Data, Presentation) + MVI (Model-View-Intent).
- **Injeção de Dependências**: Hilt (Dagger).
- **Persistência**: Room Database com Kotlinx Serialization.
- **Segurança**: Android Keystore / Encrypted DataStore para chaves locais (`localKey`).
- **Comunicação Local (Tuya v3.3)**:
  - Porta TCP `6668` e UDP `6667`
  - Framing com prefixo `0x000055AA` e sufixo `0x0000AA55`
  - Criptografia AES-128-ECB com chave derivada via `MD5(deviceId + localKey)[0:16]`
- **Pareamento**:
  - **EZ Mode (SmartConfig)**: Broadcast UDP na porta `48899`.
  - **AP Mode**: Conexão ao hotspot da lâmpada, envio de credenciais via HTTP POST (`/config`) na porta `80` e verificação de reconexão.

## 🛠 Como Compilar
Certifique-se de ter o Android Studio Hedgehog / Iguana+ e JDK 17 configurados.

```bash
# Compilar versão Debug
./gradlew assembleDebug

# Executar testes unitários
./gradlew testDebugUnitTest
```

## 📦 CI/CD
O repositório inclui uma pipeline automatizada no GitHub Actions (`.github/workflows/android.yml`) para validação de builds e testes a cada push.

## 📄 Licença
Distribuído sob a licença MIT. Veja `LICENSE` para mais detalhes.
