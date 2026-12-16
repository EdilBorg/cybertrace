package com.cybertrace.ui.view;

import com.cybertrace.application.usecase.SettingsUseCases;
import com.cybertrace.core.domain.ProviderConfig;
import com.cybertrace.core.exception.CredentialException;
import com.cybertrace.core.exception.ProviderException;
import com.cybertrace.core.port.CredentialStore;
import com.cybertrace.ui.component.*;
import com.cybertrace.ui.theme.CTColors;
import com.cybertrace.ui.theme.CTSpacing;
import com.cybertrace.ui.theme.CTTypography;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SettingsView extends JPanel implements Refreshable {
    private final CTTabbedPane tabs = new CTTabbedPane();
    private final JPanel providersPanel = Ui.column();
    private final JPanel logsPanel = Ui.column();
    private final Map<String, ProviderEditor> editors = new LinkedHashMap<>();
    private SettingsUseCases settingsUC;
    private CredentialStore credentialStore;

    public SettingsView() {
        setLayout(new BorderLayout());
        setBackground(CTColors.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, CTSpacing.SPACE_6, CTSpacing.SPACE_6, CTSpacing.SPACE_6));

        providersPanel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, 0, 0, 0));

        tabs.addTab("Fornecedores", scroll(providersPanel));
        tabs.addTab("Análise", scroll(buildAnalysisTab()));
        tabs.addTab("Interface", scroll(buildInterfaceTab()));
        tabs.addTab("Avançado", scroll(buildAdvancedTab()));
        tabs.addTab("Logs", scroll(logsPanel));
        add(tabs, BorderLayout.CENTER);
        buildLogs();
        refresh();
    }

    public void bind(SettingsUseCases settingsUC, CredentialStore credentialStore) {
        this.settingsUC = settingsUC;
        this.credentialStore = credentialStore;
        refresh();
    }

    @Override
    public void refresh() {
        loadProviders();
        buildLogs();
    }

    private JScrollPane scroll(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CTColors.BG_PRIMARY);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void loadProviders() {
        providersPanel.removeAll();
        editors.clear();
        List<ProviderConfig> configs = List.of();
        if (settingsUC != null) {
            try {
                configs = settingsUC.listProviderConfigs();
            } catch (RuntimeException ignored) {
                configs = List.of();
            }
        }
        Map<String, ProviderConfig> byId = new LinkedHashMap<>();
        for (ProviderConfig config : configs) byId.put(config.providerId(), config);
        JLabel intro = Ui.muted("As chaves são guardadas no Java KeyStore local. A chave nunca é apresentada "
            + "em texto simples depois de guardada.");
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        intro.setBorder(BorderFactory.createEmptyBorder(0, 0, CTSpacing.SPACE_4, 0));
        providersPanel.add(intro);
        for (String id : List.of("vulnradar", "shodan", "guardr")) {
            ProviderEditor editor = new ProviderEditor(id, byId.get(id));
            editors.put(id, editor);
            CTCard card = editor.card();
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
            providersPanel.add(card);
            providersPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        }
        providersPanel.add(Box.createVerticalGlue());
        providersPanel.revalidate();
        providersPanel.repaint();
    }

    private JPanel buildAnalysisTab() {
        JPanel content = Ui.column();
        content.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, 0, 0, 0));
        JLabel intro = Ui.muted("Os controlos refletem o comportamento real do motor. Opções ainda não suportadas "
            + "ficam desativadas para não simular funcionalidade.");
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(intro);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(section("Execução", List.of(
            disabledField("Perfil padrão", "Padrão"),
            disabledField("Profundidade máxima", "3"),
            disabledField("Máximo de redirecionamentos", "10"),
            disabledCheck("Seguir redirecionamentos", true),
            disabledCheck("Permitir scan ativo", false)
        )));
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(section("Limites de segurança", List.of(
            disabledCheck("Bloquear alvos privados", true),
            disabledCheck("Bloquear localhost e link-local", true),
            disabledCheck("Exigir autorização registada", true)
        )));
        JLabel note = Ui.muted("O scan ativo permanece desativado no MVP. Nenhum scanner local é executado.");
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, 0, 0, 0));
        content.add(note);
        content.add(Box.createVerticalGlue());
        return content;
    }

    private JPanel buildInterfaceTab() {
        JPanel content = Ui.column();
        content.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, 0, 0, 0));
        content.add(Ui.muted("A interface usa o tema escuro CyberTrace e não oferece temas claros no MVP."));
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(section("Aparência", List.of(
            disabledField("Tema", "Escuro (fixo)"),
            disabledField("Idioma", "Português"),
            disabledField("Densidade", "Confortável"),
            disabledCheck("Sidebar expandida", true)
        )));
        JLabel note = Ui.muted("A densidade e o estado da sidebar são ajustados automaticamente ao tamanho da janela.");
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_3, 0, 0, 0));
        content.add(note);
        content.add(Box.createVerticalGlue());
        return content;
    }

    private JPanel buildAdvancedTab() {
        JPanel content = Ui.column();
        content.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, 0, 0, 0));
        Path base = Paths.get(System.getProperty("user.home"), ".cybertrace");
        Path db = base.resolve("cybertrace.db");
        Path keystore = base.resolve("credentials.keystore");
        content.add(section("Dados locais", List.of(
            readOnly("Diretório", base.toString()),
            readOnly("Base de dados", db.toString()),
            readOnly("Tamanho da base de dados", Files.exists(db) ? Ui.bytes(fileSize(db)) : "Ainda não criada"),
            readOnly("KeyStore", keystore.toString())
        )));
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        content.add(section("Ambiente", List.of(
            readOnly("Java", System.getProperty("java.version", "—")),
            readOnly("Sistema", System.getProperty("os.name", "—") + " " + System.getProperty("os.arch", "")),
            readOnly("Aplicação", "CyberTrace 0.1.0")
        )));
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_4));
        JLabel danger = Ui.label("Operações destrutivas", CTTypography.headingSm(), CTColors.TEXT_PRIMARY);
        danger.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(danger);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        CTButton clearHistory = new CTButton("Limpar histórico", CTButton.Variant.DANGER_INLINE);
        clearHistory.setEnabled(false);
        clearHistory.setToolTipText("Operação indisponível: o histórico é append-only e não pode ser apagado pela UI.");
        clearHistory.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(clearHistory);
        CTButton reset = new CTButton("Apagar todos os dados", CTButton.Variant.DANGER_INLINE);
        reset.setEnabled(false);
        reset.setToolTipText("Operação indisponível nesta versão.");
        reset.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(Box.createVerticalStrut(CTSpacing.SPACE_2));
        content.add(reset);
        content.add(Box.createVerticalGlue());
        return content;
    }

    private void buildLogs() {
        logsPanel.removeAll();
        logsPanel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_4, 0, 0, 0));
        JLabel intro = Ui.muted("Os logs de auditoria são append-only, encadeados por HMAC e não podem ser editados pela UI.");
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);
        logsPanel.add(intro);
        logsPanel.add(Box.createVerticalStrut(CTSpacing.SPACE_4));

        Path logsDir = Paths.get(System.getProperty("user.home"), ".cybertrace", "logs");
        Path audit = logsDir.resolve("security-audit.log");
        CTCard card = new CTCard("Log de segurança");
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        JLabel auditPath = Ui.label(audit.toString(), CTTypography.mono(), CTColors.TEXT_PRIMARY);
        auditPath.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.addContent(auditPath);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        JLabel auditState = Ui.muted(Files.exists(audit)
            ? "Tamanho: " + Ui.bytes(fileSize(audit)) + " · as entradas são protegidas por HMAC."
            : "O ficheiro ainda não foi criado.");
        auditState.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.addContent(auditState);
        card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setOpaque(false);
        CTButton copy = new CTButton("Copiar caminho", CTButton.Variant.SECONDARY);
        copy.setButtonSize(CTButton.Size.COMPACT);
        copy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(audit.toString()), null);
            CTToast.show(SwingUtilities.getWindowAncestor(this), "Caminho copiado", CTToast.Type.SUCCESS);
        });
        CTButton openFolder = new CTButton("Abrir pasta", CTButton.Variant.GHOST);
        openFolder.setButtonSize(CTButton.Size.COMPACT);
        openFolder.setEnabled(Files.exists(logsDir) && Desktop.isDesktopSupported());
        openFolder.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(new File(logsDir.toString()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Não foi possível abrir a pasta.",
                    "CyberTrace", JOptionPane.ERROR_MESSAGE);
            }
        });
        actions.add(copy);
        actions.add(openFolder);
        card.addContent(actions);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        logsPanel.add(card);
        logsPanel.add(Box.createVerticalGlue());
        logsPanel.revalidate();
        logsPanel.repaint();
    }

    private JPanel section(String title, List<JComponent> children) {
        CTCard card = new CTCard(title);
        card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
        for (JComponent child : children) {
            child.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.addContent(child);
            card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
        }
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JComponent disabledField(String label, String value) {
        CTTextField field = new CTTextField(label);
        field.setText(value);
        field.setEnabled(false);
        field.setToolTipText("Controlo informativo; a alteração não é suportada nesta versão.");
        return field;
    }

    private JComponent disabledCheck(String label, boolean selected) {
        JCheckBox check = new JCheckBox(label);
        check.setFont(CTTypography.body());
        check.setForeground(CTColors.TEXT_SECONDARY);
        check.setOpaque(false);
        check.setSelected(selected);
        check.setEnabled(false);
        check.setToolTipText("Controlo informativo; a alteração não é suportada nesta versão.");
        return check;
    }

    private JComponent readOnly(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout(CTSpacing.SPACE_3, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(CTSpacing.SPACE_1, 0, CTSpacing.SPACE_1, 0));
        JLabel key = Ui.label(label, CTTypography.label(), CTColors.TEXT_SECONDARY);
        key.setPreferredSize(new Dimension(180, 20));
        JLabel val = Ui.label(value, CTTypography.mono(), CTColors.TEXT_PRIMARY);
        panel.add(key, BorderLayout.WEST);
        panel.add(val, BorderLayout.CENTER);
        return panel;
    }

    private static long fileSize(Path path) {
        try {
            return Files.size(path);
        } catch (Exception ex) {
            return -1;
        }
    }

    private class ProviderEditor {
        private final String providerId;
        private ProviderConfig config;
        private final CTCard card;
        private final CTBadge statusBadge;
        private final JLabel statusDetail;
        private final JLabel quotaLabel;
        private final CTPasswordField keyField;
        private final CTButton save;
        private final CTButton test;

        ProviderEditor(String providerId, ProviderConfig config) {
            this.providerId = providerId;
            this.config = config;
            boolean guardr = "guardr".equals(providerId);
            boolean hasKey = config != null && "[ENCRYPTED]".equals(config.apiKeyEncrypted());
            boolean enabled = config != null && config.enabled();

            card = new CTCard(providerName(providerId));
            card.setSubtitle(providerSubtitle(providerId));
            card.setContentLayout(new BoxLayout(card.getContentPanel(), BoxLayout.Y_AXIS));
            card.getContentPanel().setBorder(BorderFactory.createEmptyBorder(
                CTSpacing.SPACE_2, CTSpacing.SPACE_4, CTSpacing.SPACE_4, CTSpacing.SPACE_4));

            // Determine status: distinguish between credential storage, auth verification, and legal approval
            String statusText;
            CTBadge statusBadgeValue;
            if (guardr) {
                if (enabled && hasKey) {
                    statusText = "Termos pendentes · Chave guardada";
                    statusBadgeValue = CTBadge.warning("Termos pendentes");
                } else if (hasKey) {
                    statusText = "Chave guardada · Termos pendentes";
                    statusBadgeValue = CTBadge.warning("Termos pendentes");
                } else {
                    statusText = "Termos pendentes · Introduza uma chave API";
                    statusBadgeValue = CTBadge.neutral("Termos pendentes");
                }
            } else if (enabled && hasKey) {
                statusText = "Configurado";
                statusBadgeValue = CTBadge.success("Configurado");
            } else if (hasKey) {
                statusText = "Chave guardada · Não ativado";
                statusBadgeValue = CTBadge.neutral("Chave guardada");
            } else {
                statusText = "Introduza uma chave API para ativar o fornecedor.";
                statusBadgeValue = CTBadge.neutral("Não configurado");
            }

            statusBadge = statusBadgeValue;
            statusDetail = Ui.muted(statusText);
            JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
            statusRow.setOpaque(false);
            statusRow.add(statusBadge);
            statusRow.add(statusDetail);
            statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.addContent(statusRow);
            card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));

            // Allow credential input for all providers (including Guardr for storage)
            keyField = new CTPasswordField("Chave API");
            keyField.setPlaceholder(hasKey ? "Chave guardada — introduza uma nova para substituir" : "Chave API");
            keyField.setEnabled(true); // Allow input for all providers
            card.addContent(keyField);
            card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_2));
            
            // Quota label - will be updated after connection test
            quotaLabel = Ui.muted("Quota: —");
            card.addContent(quotaLabel);
            card.addContent(Box.createVerticalStrut(CTSpacing.SPACE_3));

            // Save button: enabled for all providers to allow credential storage
            save = new CTButton("Guardar", CTButton.Variant.PRIMARY);
            save.setButtonSize(CTButton.Size.COMPACT);
            save.setEnabled(true);
            save.setToolTipText(guardr ? "Guarda a chave no KeyStore. Ativação requer aprovação de termos." : null);
            save.addActionListener(e -> saveProvider());
            
            // Test button: only enabled when not Guardr (legal gate), has key, and is enabled
            test = new CTButton("Testar ligação", CTButton.Variant.SECONDARY);
            test.setButtonSize(CTButton.Size.COMPACT);
            boolean testEnabled = !guardr && enabled && hasKey;
            test.setEnabled(testEnabled);
            test.setToolTipText(testEnabled ? null : guardr ? "Teste de ligação indisponível: aprovação de termos pendente." 
                : enabled && !hasKey ? "Guarde primeiro a chave API." : "Ative o fornecedor para testar.");
            test.addActionListener(e -> testProvider());
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, CTSpacing.SPACE_2, 0));
            actions.setOpaque(false);
            actions.add(save);
            actions.add(test);
            actions.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.addContent(actions);
        }

        CTCard card() { return card; }

        private void saveProvider() {
            String key = keyField.getPassword();
            boolean guardr = "guardr".equals(providerId);
            try {
                if (key.isBlank() && !(config != null && "[ENCRYPTED]".equals(config.apiKeyEncrypted()))) {
                    keyField.setError("Introduza a chave API.");
                    return;
                }
                ProviderConfig updated;
                if (key.isBlank()) {
                    // User wants to enable provider without changing key (key already stored)
                    updated = new ProviderConfig(providerId, true, "[ENCRYPTED]",
                        config == null ? List.of() : config.defaultScanners(),
                        config == null ? 0 : config.quotaLimit(),
                        config == null ? 0 : config.quotaWindowSeconds());
                } else {
                    // Store new key
                    updated = new ProviderConfig(providerId, true, key,
                        config == null ? List.of() : config.defaultScanners(),
                        config == null ? 0 : config.quotaLimit(),
                        config == null ? 0 : config.quotaWindowSeconds());
                }
                settingsUC.updateProviderConfig(providerId, updated);
                
                // Verify credential was actually stored
                if (!credentialStore.exists(providerId)) {
                    throw new RuntimeException("Credential was not persisted");
                }
                
                // Clear password field after successful save
                keyField.setPassword("");
                
                String successMsg = guardr ? "Chave Guardr guardada. Ativação requer aprovação de termos." : "Fornecedor guardado";
                CTToast.show(SwingUtilities.getWindowAncestor(this.card), successMsg, CTToast.Type.SUCCESS);
                refresh();
            } catch (CredentialException ex) {
                keyField.setError("Erro no KeyStore: " + ex.getMessage());
            } catch (ProviderException ex) {
                keyField.setError("Erro no fornecedor: " + ex.getMessage());
            } catch (RuntimeException ex) {
                keyField.setError("Erro ao guardar: " + ex.getMessage());
            }
        }

        private void testProvider() {
            if (settingsUC == null) return;
            boolean guardr = "guardr".equals(providerId);
            
            // For Guardr, show legal approval message instead of testing
            if (guardr) {
                CTToast.show(SwingUtilities.getWindowAncestor(this.card), 
                    "Teste de ligação indisponível: aprovação de termos pendente (DEC-017).", CTToast.Type.WARNING);
                return;
            }
            
            test.setEnabled(false);
            test.setText("A testar…");
            var future = settingsUC.testProviderConnection(providerId);
            future.whenComplete((result, error) -> SwingUtilities.invokeLater(() -> {
                test.setText("Testar ligação");
                test.setEnabled(true);
                if (error != null || result == null) {
                    statusDetail.setText("Teste falhou: " + (error == null ? "sem resposta" : error.getMessage()));
                    statusDetail.setForeground(CTColors.STATUS_CRITICAL);
                    quotaLabel.setText("Quota: —");
                    return;
                }
                if (result.success()) {
                    statusBadge.setText("Conectado");
                    statusBadge.setForeground(CTColors.STATUS_SUCCESS);
                    statusDetail.setText(result.message() == null ? "Ligação validada."
                        : result.message() + (result.quotaRemaining() > 0
                            ? " · quota restante: " + result.quotaRemaining() : ""));
                    statusDetail.setForeground(CTColors.TEXT_SECONDARY);
                    // Update quota label with real quota information
                    if (result.quotaRemaining() > 0) {
                        quotaLabel.setText("Quota: " + result.quotaRemaining() + " disponível");
                    } else {
                        quotaLabel.setText("Quota: ilimitada ou não informada");
                    }
                } else {
                    statusBadge.setText("Erro");
                    statusBadge.setForeground(CTColors.STATUS_CRITICAL);
                    statusDetail.setText(result.message() == null ? "Ligação recusada." : result.message());
                    statusDetail.setForeground(CTColors.STATUS_CRITICAL);
                    quotaLabel.setText("Quota: —");
                }
            }));
        }
    }

    private static String providerName(String id) {
        return switch (id) {
            case "vulnradar" -> "VulnRadar";
            case "shodan" -> "Shodan";
            case "guardr" -> "Guardr";
            default -> id;
        };
    }

    private static String providerSubtitle(String id) {
        return switch (id) {
            case "vulnradar" -> "Análise passiva de headers, TLS, cookies e conteúdo público.";
            case "shodan" -> "Inteligência de infraestrutura pública, apresentada separadamente dos findings.";
            case "guardr" -> "Integração condicional sujeita a aprovação de termos.";
            default -> "";
        };
    }
}
