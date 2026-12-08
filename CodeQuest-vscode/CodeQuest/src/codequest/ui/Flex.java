package codequest.ui;

/** Componente la cui altezza dipende dalla larghezza disponibile (testo a capo, ecc.). */
interface Flex {
    int heightFor(int width);
}
