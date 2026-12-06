package com.elcacique.parking.ui;

final class Theme {

    private Theme() {
    }

    static String stylesheet() {
        return Theme.class.getResource("/styles.css").toExternalForm();
    }
}
