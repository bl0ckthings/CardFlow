package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.service.FeeService;
import com.vaadintest.cardflow.service.FeeService.FeeRule;

import java.text.NumberFormat;
import java.util.Locale;

@PageTitle("Tarification")
@Route(value = "fees", layout = MainLayout.class)
public class FeesView extends VerticalLayout {

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    private final FeeService feeService;
    private final Div simulatorResult = new Div();

    public FeesView(FeeService feeService) {
        this.feeService = feeService;
        addClassName("page");
        setSizeFull();

        H1 title = new H1("Frais de transaction");
        title.addClassName("page-title");

        Span subtitle = new Span("Grille tarifaire appliquée au processing des paiements");
        subtitle.addClassName("page-subtitle");

        Button export = new Button("Exporter la grille");
        export.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        export.addClickListener(event -> Notification.show("Export simulé"));

        HorizontalLayout header = new HorizontalLayout(new Div(title, subtitle), export);
        header.addClassName("page-header");
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        Div info = new Div(new Span("Tarifs applicables au 01/05/2026"), new Span("Les frais sont exprimés en € par transaction + % du montant."));
        info.addClassName("info-banner");

        Grid<FeeRule> grid = new Grid<>(FeeRule.class, false);
        grid.addClassName("data-grid");
        grid.addColumn(FeeRule::product).setHeader("Produit / Service").setAutoWidth(true);
        grid.addColumn(FeeRule::zone).setHeader("Zone").setAutoWidth(true);
        grid.addColumn(rule -> CURRENCY_FORMAT.format(rule.fixedFee())).setHeader("Frais fixe").setAutoWidth(true);
        grid.addColumn(FeeRule::variableRateLabel).setHeader("Frais variable").setAutoWidth(true);
        grid.setItems(feeService.getRules());

        H2 simulatorTitle = new H2("Simulateur de frais");
        simulatorTitle.addClassName("section-title");

        NumberField amount = new NumberField("Montant de la transaction");
        amount.setId("feeAmount");
        amount.setValue(100.0);
        amount.setSuffixComponent(new Span("€"));

        ComboBox<FeeRule> ruleSelector = new ComboBox<>("Produit / Service");
        ruleSelector.setId("feeRule");
        ruleSelector.setItems(feeService.getRules());
        ruleSelector.setItemLabelGenerator(rule -> rule.product() + " - " + rule.zone());
        ruleSelector.setValue(feeService.getRules().get(0));

        Button calculate = new Button("Calculer");
        calculate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        calculate.addClickListener(event -> updateSimulator(amount.getValue(), ruleSelector.getValue()));

        FormLayout simulatorForm = new FormLayout(amount, ruleSelector, calculate);
        simulatorForm.addClassName("simulator-form");

        simulatorResult.addClassName("fee-result");
        updateSimulator(amount.getValue(), ruleSelector.getValue());

        HorizontalLayout simulator = new HorizontalLayout(simulatorForm, simulatorResult);
        simulator.addClassName("simulator-card");
        simulator.setWidthFull();

        add(header, info, grid, simulatorTitle, simulator);
    }

    private void updateSimulator(Double amount, FeeRule rule) {
        simulatorResult.removeAll();
        if (amount == null || amount <= 0 || rule == null) {
            simulatorResult.add(new Span("Saisissez un montant valide"));
            return;
        }

        double fee = feeService.calculateFee(amount, rule);
        double variableFee = feeService.calculateVariableFee(amount, rule);
        double netAmount = feeService.calculateNetAmount(amount, fee);

        Span label = new Span("Coût de la transaction");
        label.addClassName("fee-label");

        Span total = new Span(CURRENCY_FORMAT.format(fee));
        total.addClassName("fee-total");

        Span fixed = new Span("Frais fixe : " + CURRENCY_FORMAT.format(rule.fixedFee()));
        Span variable = new Span("Frais variable (" + String.format(Locale.FRANCE, "%.2f", rule.variableRate() * 100) + "%) : " + CURRENCY_FORMAT.format(variableFee));
        Span net = new Span("Montant net reçu : " + CURRENCY_FORMAT.format(netAmount));
        net.addClassName("fee-net");

        simulatorResult.add(label, total, fixed, variable, net);
    }
}
