module cl.duoc.veterinaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.veterinaria to javafx.fxml;
    opens cl.duoc.veterinaria.controller to javafx.fxml;
    opens cl.duoc.veterinaria.model to javafx.base;

    exports cl.duoc.veterinaria;
    exports cl.duoc.veterinaria.controller;
    exports cl.duoc.veterinaria.model;
    exports cl.duoc.veterinaria.exception;
    exports cl.duoc.veterinaria.dao;
    exports cl.duoc.veterinaria.repository;
    exports cl.duoc.veterinaria.util;
}