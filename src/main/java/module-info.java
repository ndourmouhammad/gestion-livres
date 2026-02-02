module sn.mouhammad.isi.gestionlivres {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires static lombok;
    requires java.validation;
    requires org.hibernate.validator;
    requires java.sql;

    opens sn.mouhammad.isi.gestionlivres to javafx.fxml;
    opens sn.mouhammad.isi.gestionlivres.entity;
    opens sn.mouhammad.isi.gestionlivres.repository.implement to javafx.base;

    exports sn.mouhammad.isi.gestionlivres;
    exports sn.mouhammad.isi.gestionlivres.entity;
}