def settings_preview(argument, key=value):
    dict = {1:'a', 2:'b', 3:'c'}
    x = dict[1]
    expr = (1+2)*3 << 4**5 & 16
    if expr == 0 or abs(expr) < 0: print('weird'); return
    settings_preview(key=1)

foo =\
    bar

def no_params():
    return globals()
