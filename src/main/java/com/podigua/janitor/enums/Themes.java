package com.podigua.janitor.enums;

import atlantafx.base.theme.*;

import java.util.Arrays;

/**
 * 主题
 *
 * @author podigua
 * @date 2024/03/18
 */
public enum Themes {
    /**
     * PrimerLight
     */
    primer_light("Primer Light", new PrimerLight(), true),
    /**
     * PrimerDark
     */
    primer_dark("Primer Dark", new PrimerDark(), false),
    /**
     * NordLight
     */
    nord_light("Nord Light", new NordLight(), true),
    /**
     * NordDark
     */
    nord_dark("Nord Dark", new NordDark(), false),
    /**
     * CupertinoLight
     */
    cupertino_light("Cupertino Light", new CupertinoLight(), true),
    /**
     * CupertinoDark
     */
    cupertino_dark("Cupertino Dark", new CupertinoDark(), false),
    /**
     * Dracula
     */
    dracula("Dracula", new Dracula(), false);
    private String label;
    private final Theme theme;
    private final boolean light;

    Themes(String label, Theme theme, boolean light) {
        this.label = label;
        this.theme = theme;
        this.light = light;
    }

    public static Themes of(String nameOrLabel) {
        return Arrays.stream(Themes.values()).filter(item -> item.name().equals(nameOrLabel) || item.label().equals(nameOrLabel)).findFirst().orElse(null);
    }

    @Override
    public String toString() {
        return theme.getName();
    }

    public Theme theme() {
        return this.theme;
    }

    public boolean light() {
        return this.light;
    }

    public String label() {
        return this.label;
    }
}
