package vanier.com.programmingpatternslia.App.Controllers;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.VBox;
import vanier.com.programmingpatternslia.App.Controllers.Locale.GlobalLocale;
import vanier.com.programmingpatternslia.App.Controllers.Locale.LocaleModifier;

import java.util.Locale;
import java.util.ResourceBundle;

public class WaitingListAdminController implements LocaleModifier{
    @FXML
    public VBox sidebar;
    @FXML
    public Button Skip,Promote;
    @FXML
    public TableColumn Participant,Position,Status;
    private final ChangeListener<Locale> localeListener = (observable, oldLocale, newLocale) -> updateLanguage();
    @FXML
    public Label WaitingList;
    @FXML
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
        WaitingList.setText(bundle.getString("label.waitinglist"));
        Skip.setText(bundle.getString("button.skip"));
        Promote.setText(bundle.getString("button.promote"));
        Participant.setText(bundle.getString("label.participant"));
        Position.setText(bundle.getString("label.position"));
        Status.setText(bundle.getString("label.status"));
    }
}