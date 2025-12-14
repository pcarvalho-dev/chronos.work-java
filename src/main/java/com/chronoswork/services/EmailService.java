package com.chronoswork.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.from}")
    private String fromEmail;
    
    @Value("${app.frontend.url}")
    private String frontendUrl;
    
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    
    private void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (MessagingException e) {
            System.err.println("Error sending email: " + e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    public void sendWelcomeEmail(String to, String name) {
        String html = generateWelcomeEmailHtml(name);
        sendEmail(to, "Bem-vindo ao Chronos.work!", html);
    }
    
    public void sendPasswordResetEmail(String to, String name, String resetToken) {
        String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;
        String html = generatePasswordResetEmailHtml(name, resetUrl);
        sendEmail(to, "Recuperação de Senha - Chronos.work", html);
    }
    
    public void sendInvitationEmail(String to, String name, String code, String managerName) {
        String html = generateInvitationEmailHtml(name, code, managerName);
        sendEmail(to, "Convite para Chronos.work", html);
    }
    
    public void sendRegistrationConfirmationEmail(String to, String name) {
        String html = generateRegistrationConfirmationEmailHtml(name);
        sendEmail(to, "Cadastro Realizado - Chronos.work", html);
    }
    
    public void sendApprovalEmail(String to, String name) {
        String loginUrl = frontendUrl + "/login";
        String html = generateApprovalEmailHtml(name, loginUrl);
        sendEmail(to, "Conta Aprovada - Chronos.work", html);
    }
    
    public void sendRejectionEmail(String to, String name, String reason) {
        String html = generateRejectionEmailHtml(name, reason);
        sendEmail(to, "Cadastro Não Aprovado - Chronos.work", html);
    }
    
    private String generateWelcomeEmailHtml(String name) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Bem-vindo ao Chronos.work!</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>Seu cadastro foi realizado com sucesso no Chronos.work.</p>
                        <p>Agora você pode começar a registrar suas horas de trabalho e gerenciar seu tempo de forma eficiente.</p>
                        <p><strong>Próximos passos:</strong></p>
                        <ul>
                            <li>Complete seu perfil com informações adicionais</li>
                            <li>Adicione uma foto de perfil</li>
                            <li>Comece a registrar seu ponto (check-in/check-out)</li>
                        </ul>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name);
    }
    
    private String generatePasswordResetEmailHtml(String name, String resetUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #FF9800; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .button {
                        display: inline-block;
                        padding: 12px 24px;
                        background-color: #FF9800;
                        color: white;
                        text-decoration: none;
                        border-radius: 4px;
                        margin: 20px 0;
                    }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                    .warning { color: #d32f2f; font-weight: bold; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Recuperação de Senha</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>Recebemos uma solicitação para redefinir a senha da sua conta no Chronos.work.</p>
                        <p>Clique no botão abaixo para criar uma nova senha:</p>
                        <div style="text-align: center;">
                            <a href="%s" class="button">Redefinir Senha</a>
                        </div>
                        <p>Ou copie e cole o link abaixo no seu navegador:</p>
                        <p style="word-break: break-all; color: #666;">%s</p>
                        <p class="warning">Este link expira em 1 hora.</p>
                        <p>Se você não solicitou a recuperação de senha, ignore este email. Sua senha permanecerá inalterada.</p>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name, resetUrl, resetUrl);
    }
    
    private String generateInvitationEmailHtml(String name, String code, String managerName) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #2196F3; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .code { 
                        background-color: #e3f2fd; 
                        padding: 15px; 
                        text-align: center; 
                        font-size: 24px; 
                        font-weight: bold; 
                        letter-spacing: 2px;
                        border-radius: 4px;
                        margin: 20px 0;
                    }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Convite para Chronos.work</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>%s convidou você para fazer parte da equipe no Chronos.work.</p>
                        <p>Use o código abaixo para se cadastrar:</p>
                        <div class="code">%s</div>
                        <p><strong>Próximos passos:</strong></p>
                        <ul>
                            <li>Acesse o sistema de cadastro</li>
                            <li>Digite o código de convite acima</li>
                            <li>Complete seu cadastro com suas informações</li>
                            <li>Aguarde a aprovação do gestor</li>
                        </ul>
                        <p>Este código expira em 7 dias.</p>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name, managerName, code);
    }
    
    private String generateRegistrationConfirmationEmailHtml(String name) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .info { background-color: #e8f5e8; padding: 15px; border-radius: 4px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Cadastro Realizado!</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>Seu cadastro foi realizado com sucesso no Chronos.work.</p>
                        <div class="info">
                            <p><strong>Status:</strong> Aguardando aprovação do gestor</p>
                            <p>Você receberá um email assim que sua conta for aprovada e ativada.</p>
                        </div>
                        <p>Enquanto isso, você pode:</p>
                        <ul>
                            <li>Revisar as informações do seu cadastro</li>
                            <li>Entrar em contato com seu gestor se necessário</li>
                        </ul>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name);
    }
    
    private String generateApprovalEmailHtml(String name, String loginUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .button {
                        display: inline-block;
                        padding: 12px 24px;
                        background-color: #4CAF50;
                        color: white;
                        text-decoration: none;
                        border-radius: 4px;
                        margin: 20px 0;
                    }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Conta Aprovada!</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>Sua conta foi aprovada pelo gestor e está ativa no Chronos.work.</p>
                        <p>Agora você pode acessar o sistema e começar a registrar suas horas de trabalho.</p>
                        <div style="text-align: center;">
                            <a href="%s" class="button">Acessar Sistema</a>
                        </div>
                        <p><strong>Próximos passos:</strong></p>
                        <ul>
                            <li>Complete seu perfil com informações adicionais</li>
                            <li>Adicione uma foto de perfil</li>
                            <li>Comece a registrar seu ponto (check-in/check-out)</li>
                        </ul>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name, loginUrl);
    }
    
    private String generateRejectionEmailHtml(String name, String reason) {
        String reasonSection = reason != null && !reason.isEmpty() 
            ? "<div class=\"reason\"><p><strong>Motivo:</strong> " + reason + "</p></div>" 
            : "";
        
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #f44336; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .reason { background-color: #ffebee; padding: 15px; border-radius: 4px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Cadastro Não Aprovado</h1>
                    </div>
                    <div class="content">
                        <h2>Olá, %s!</h2>
                        <p>Infelizmente, seu cadastro não foi aprovado pelo gestor.</p>
                        %s
                        <p>Se você acredita que houve um erro, entre em contato com seu gestor para mais informações.</p>
                    </div>
                    <div class="footer">
                        <p>Este é um email automático, por favor não responda.</p>
                        <p>&copy; 2025 Chronos.work - Sistema de Controle de Ponto</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(name, reasonSection);
    }
}
