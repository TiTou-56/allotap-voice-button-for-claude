<img src="docs/icon.png" width="96" alt="AlloTap icon">

# AlloTap: voice button for Claude on Android

**Start Claude voice mode from your earbuds, your Bluetooth car kit or your phone's side button.**

[Français](#français)

Android lets you choose Claude as your digital assistant. But on some phones, the earbud button and the side button won't open it. On the Galaxy A53, for example, holding the side button only offers Bixby. AlloTap fills that gap: it's a tiny app that receives the button press and opens your default assistant.

- **No permissions.** No microphone, no internet, no accessibility service. The only link in the app, to my site, opens in your browser if you tap it.
- **Tiny**, with no pop-ups and no tracking.
- Works from an earbud or headset button, a double press on the side button, or the app icon.

<img src="docs/screenshot-en.png" width="300" alt="AlloTap settings screen">

> **Unofficial project.** Not affiliated with or endorsed by Anthropic. "Claude" is a trademark of Anthropic.

## Install

1. Download the APK from the [Releases](../../releases) page and open it. Android will warn you because it doesn't come from the Play Store.
2. Open AlloTap and set Claude as the digital assistant (step 1 on the screen).
3. Tap **Test now**. If voice mode doesn't open, try another method in the list.
4. **Earbuds or car kit:** use your usual "voice assistant" gesture. If the phone asks which app to use, choose AlloTap, then **Always**.
5. **Samsung side button:** Settings > Advanced features > Side button > Double press > Open app > AlloTap.

To get back to the settings, long-press the AlloTap icon, then tap **Settings**.

You need Android 10 or newer and the [Claude app](https://play.google.com/store/apps/details?id=com.anthropic.claude).

## Tested on

| Phone | Side button (double press) | Bluetooth earbuds | Method |
|---|---|---|---|
| Samsung Galaxy A53 5G | ✅ | ✅ | Through the system |

Does it work on yours? Open an issue with your phone model and the method you used.

## Good to know

- AlloTap opens whichever assistant is set as default, so it should also work with others. Only Claude has been tested.
- Some phones or earbuds always send the button to their own assistant. The **Recent presses** list shows whether your gesture reaches AlloTap.
- **Locked screen:** AlloTap can't unlock your phone, so it doesn't work while the phone is locked with a PIN, pattern or fingerprint. The fix is Android's **Extend Unlock**, which keeps your usual lock but holds the phone unlocked in situations you choose. On my Galaxy A53, with the screen off, the earbud button and the side button both open voice mode with either of these options:
  - **On-body detection**: while you carry the phone.
  - **Trusted devices**: while your earbuds or Bluetooth speaker are connected.

  On Samsung, it's in Settings > Lock screen and AOD > Extend Unlock. You have to unlock the phone once first, and again after 4 hours at most. During that time, anyone holding your phone can use it. If you turned on **App lock** in the Claude app, it may still ask for your fingerprint.
- Method 1 uses an Android function that isn't part of the public SDK (`SearchManager.launchAssist`), so a future Android update could break it. Methods 2 to 4 use the public `Activity.showAssist`.
- Check your local rules before wearing earbuds on the road. In France, they're banned while driving or riding.

## Build

On Linux x86_64, with JDK 17 or newer, `curl`, `zip` and `unzip`:

```bash
./build.sh   # creates out/AlloTap.apk
```

The script downloads the Android tools and checks their SHA-256. A build you make yourself is signed with a different key, so uninstall the released version first.

SHA-256 fingerprint of the release signing certificate:

```
63:31:F0:06:5E:30:0E:18:5D:C7:5D:78:58:64:6D:C3:05:E0:80:30:F0:22:F1:79:66:36:B8:23:A2:07:71:4E
```

## Contributing

AlloTap is open source, and I'm the only one who publishes the official versions. Want to add a feature, fix something or help out? Open an issue here, or write to me through the [contact form on my site](https://titoumesh34.com/#contact). French or English, both are fine.

## Who made this

**The idea and the testing are mine. The code was written by Claude, Anthropic's AI.**

I'm TitouMesh34 – T+T, a small workshop in Hérault, in the south of France: custom 3D printing, hand-forged pieces and mesh radio boxes. If AlloTap helped you out, come and have a look: **[titoumesh34.com](https://titoumesh34.com)**

These projects helped show what's possible: [AssistTrigger](https://github.com/jukkapirinen/AssistTrigger), [MiCTS](https://github.com/parallelcc/MiCTS), [Hey Claude for Android](https://github.com/serifdrms/hey-claude-android) and [Voice Claude](https://github.com/bartelspeter/voice-claude).

[MIT License](LICENSE)

---

## Français

<img src="docs/screenshot-fr.png" width="300" alt="Écran de réglages AlloTap">

**Lance le mode vocal de Claude depuis tes écouteurs, ton kit Bluetooth ou la touche latérale du téléphone.**

Sur certains téléphones, comme le Galaxy A53, ces boutons n'ouvrent pas Claude, même s'il est choisi comme assistant. AlloTap reçoit l'appui et ouvre l'assistant par défaut. Aucune autorisation demandée : ni micro, ni internet.

1. Télécharge l'APK dans les [Releases](../../releases) et ouvre-le. Android prévient parce qu'il ne vient pas du Play Store.
2. Ouvre AlloTap et mets Claude en assistant numérique (étape 1 à l'écran).
3. Appuie sur **Tester maintenant**. Si le vocal ne s'ouvre pas, essaie une autre méthode.
4. **Écouteurs ou kit voiture :** fais ton geste « assistant vocal » habituel. Si le téléphone demande quelle appli utiliser, choisis AlloTap, puis **Toujours**.
5. **Touche latérale Samsung :** Réglages > Fonctions avancées > Touche latérale > Double appui > Ouvrir une application > AlloTap.

Pour revenir aux réglages : appui long sur l'icône d'AlloTap, puis **Réglages**.

Il te faut Android 10 ou plus récent et l'[appli Claude](https://play.google.com/store/apps/details?id=com.anthropic.claude).

### Bon à savoir

- AlloTap ouvre l'assistant choisi par défaut sur le téléphone, donc elle devrait aussi marcher avec d'autres assistants. Seul Claude a été testé.
- Pour l'instant, elle n'a été testée que sur un Samsung Galaxy A53 5G (écouteurs Bluetooth et touche latérale, méthode 1 « Par le système »). Si tu l'essaies sur un autre téléphone, ouvre une « issue » avec ton modèle et la méthode utilisée.
- Certains téléphones ou écouteurs envoient toujours le bouton à leur propre assistant. La liste **Derniers appuis reçus** te montre si ton geste arrive jusqu'à AlloTap.
- **Écran verrouillé :** AlloTap ne peut pas déverrouiller ton téléphone, donc elle ne marche pas quand il est verrouillé par un code, un schéma ou une empreinte. La solution, c'est l'option **Prolonger le déverrouillage** d'Android (Extend Unlock) : elle garde ton verrouillage habituel, mais laisse le téléphone déverrouillé dans les situations que tu choisis. Sur mon Galaxy A53, écran éteint, le bouton des écouteurs et la touche latérale ouvrent bien le vocal avec l'une ou l'autre de ces options :
  - **Appareil porté** : tant que tu as le téléphone sur toi.
  - **Appareils de confiance** : tant que tes écouteurs ou ton enceinte Bluetooth sont connectés.

  Sur Samsung, c'est dans Paramètres > Écran de verrouillage et AOD > Prolonger le déverrouillage. Il faut déverrouiller le téléphone une première fois, puis de nouveau au bout de 4 heures maximum. Pendant ce temps, quelqu'un qui prend ton téléphone peut s'en servir. Si tu as activé **App lock** dans l'appli Claude, elle peut quand même te demander ton empreinte.
- La méthode 1 utilise une fonction d'Android qui n'est pas publique (`SearchManager.launchAssist`), donc une future mise à jour d'Android pourrait la casser. Les méthodes 2 à 4 utilisent la fonction publique `Activity.showAssist`.
- En France, les écouteurs sont interdits en conduisant, y compris à deux-roues. Un kit intégré au casque est autorisé.

Projet non officiel, sans lien avec Anthropic.

**Contribuer :** AlloTap est open source, et je suis le seul à publier les versions officielles. Pour ajouter une fonction, corriger un truc ou donner un coup de main, ouvre une « issue » ici ou écris-moi par le [formulaire de contact de mon site](https://titoumesh34.com/#contact).

**Qui a fait ça ?** L'idée et les tests sont de moi, le code a été écrit par Claude, l'IA d'Anthropic. Je suis TitouMesh34 – T+T, un petit atelier dans l'Hérault : impression 3D sur mesure, forge et boîtiers radio mesh. Si AlloTap t'a dépanné, passe faire un tour : **[titoumesh34.com](https://titoumesh34.com)**
