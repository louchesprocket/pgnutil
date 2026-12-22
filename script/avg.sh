#!/bin/bash

awk '{ total += $7; count++} END { print total/count }' $1
