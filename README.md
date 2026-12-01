# Kokiya Daily Register - Android ऐप

ऐप का पूरा UI और हिसाब `app/src/main/assets/index.html` में है।

## बिना कंप्यूटर के APK बनाना (GitHub से)
1. github.com पर मुफ़्त खाता बनाइए और नया रिपॉज़िटरी बनाइए।
2. इस फ़ोल्डर की सारी फ़ाइलें (छिपे हुए `.github` फ़ोल्डर समेत) उसमें अपलोड कीजिए।
3. रिपॉज़िटरी में **Actions** टैब खोलिए। "Build APK" अपने-आप चलेगा (2 से 5 मिनट)।
4. पूरा होने पर उस रन के नीचे **Artifacts** में `BharatPetrolPump-APK` डाउनलोड कीजिए।
5. ज़िप खोलकर `app-debug.apk` फ़ोन में इंस्टॉल कीजिए (अनजान स्रोत की अनुमति देनी पड़ेगी)।

## Android Studio से
File → Open → यह फ़ोल्डर, फिर Build → Build APK(s)।
