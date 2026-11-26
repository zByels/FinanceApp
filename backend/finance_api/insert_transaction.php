<?php
require_once 'config.php'; require_once 'conection.php'; $d=body();
$q=$pdo->prepare('INSERT INTO transactions(userId,description,amount,date,type,accountId,categoryId) VALUES(?,?,?,?,?,?,?)');
$q->execute([(int)($d['userId']??0),$d['description']??'',(float)($d['amount']??0),$d['date']??date('Y-m-d'),$d['type']??'expense',$d['accountId']??null,$d['categoryId']??null]);
respond(['success'=>true,'id'=>(int)$pdo->lastInsertId()]);
