<?php
require_once 'config.php'; require_once 'conection.php'; $d=body();
$q=$pdo->prepare('UPDATE transactions SET description=?,amount=?,date=?,type=?,accountId=?,categoryId=? WHERE id=? AND userId=?');
$q->execute([$d['description']??'',(float)($d['amount']??0),$d['date']??date('Y-m-d'),$d['type']??'expense',$d['accountId']??null,$d['categoryId']??null,(int)($d['id']??0),(int)($d['userId']??0)]);
respond(['success'=>true,'updated'=>$q->rowCount()]);
