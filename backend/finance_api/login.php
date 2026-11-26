<?php
require_once 'config.php'; require_once 'conection.php';
$d=body(); $name=trim($d['name'] ?? $d['username'] ?? $d['user'] ?? ''); $pass=$d['password'] ?? '';
if($name==='' || $pass==='') respond(['success'=>false,'message'=>'Informe usuário e senha.'],400);
$q=$pdo->prepare('SELECT id,name,email,password FROM users WHERE name=? OR email=? LIMIT 1'); $q->execute([$name,$name]); $u=$q->fetch();
if(!$u || !password_verify($pass,$u['password'])) respond(['success'=>false,'message'=>'Usuário ou senha inválidos.'],401);
unset($u['password']); $u['userId']=(int)$u['id']; $u['id']=(int)$u['id']; respond(['success'=>true,'user'=>$u,'userId'=>$u['userId'],'message'=>'Login realizado.']);
