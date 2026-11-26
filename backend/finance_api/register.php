<?php
require_once 'config.php'; require_once 'conection.php';
$d=body(); $name=trim($d['name'] ?? $d['username'] ?? ''); $email=trim($d['email'] ?? ''); $password=$d['password'] ?? '';
if($name==='' || $password==='') respond(['success'=>false,'message'=>'Informe usuário e senha.'],400);
try { $hash=password_hash($password,PASSWORD_DEFAULT); $q=$pdo->prepare('INSERT INTO users (name,email,password) VALUES (?,?,?)'); $q->execute([$name,$email,$hash]); respond(['success'=>true,'userId'=>(int)$pdo->lastInsertId(),'message'=>'Cadastro realizado.']); }
catch(PDOException $e){ respond(['success'=>false,'message'=>'Não foi possível cadastrar. Verifique se o usuário já existe.'],409); }
