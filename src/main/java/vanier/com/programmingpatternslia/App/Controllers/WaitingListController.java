package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.VBox;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.util.Locale;
import java.util.ResourceBundle;

public class WaitingListController implements LocaleModifier {
    @FXML
    public VBox sidebar;
    @FXML
    public Label WaitingListLBL;
    @FXML
    public TableColumn ConferenceTC,PositionTC,StatusTC;
    @FXML
    public Button CancelBTN;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();

    public void initialize() {
        GlobalLocale.currentLocaleProperty().addListener(new WeakChangeListener<>(localeListener));
        updateLanguage();
    }
    @Override
    public void updateLanguage() {
        ResourceBundle bundle = ResourceBundle.getBundle(
                "vanier.com.programmingpatternslia.Internalization.file",
                GlobalLocale.getCurrentLocale()
        );
        WaitingListLBL.setText(bundle.getString("label.waitinglist"));
        ConferenceTC.setText(bundle.getString("label.conference"));
        PositionTC.setText(bundle.getString("label.position"));
        StatusTC.setText(bundle.getString("label.status"));
        CancelBTN.setText(bundle.getString("button.cancel"));
    }
}
